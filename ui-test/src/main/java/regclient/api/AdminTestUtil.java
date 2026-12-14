package regclient.api;

import io.mosip.testrig.apirig.utils.NotificationListener;
import io.restassured.response.Response;
import regclient.utils.TestDataReader;

import org.apache.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;

import com.github.javafaker.Faker;

import javax.ws.rs.core.MediaType;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.TimeZone;

public class AdminTestUtil extends BaseTestCase {

	private static final Logger logger = Logger.getLogger(AdminTestUtil.class);
	public static String token;
	public static final int OTP_CHECK_INTERVAL = 10000;
	public static String tokenRoleIdRepo = "idrepo";
	public static String tokenRoleAdmin = "admin";
	public static boolean initialized = false;
	private static String zoneMappingRequest = "/config/Authorization/zoneMappingRequest.json";

	public static String getmachinespecificationsID(String role) {
		String machineDetails = RestClient
				.getRequestWithCookie(ApplnURI + "/v1/masterdata/machinespecifications/all", MediaType.APPLICATION_JSON,
						MediaType.APPLICATION_JSON, COOKIENAME, new KernelAuthentication().getTokenByRole(role))
				.asString();

		JSONObject jsonObject = new JSONObject(machineDetails);

		JSONObject responseObject = jsonObject.getJSONObject("response");
		JSONArray dataArray = responseObject.getJSONArray("data");

		JSONObject firstItem = dataArray.getJSONObject(0);
		String idValue = firstItem.getString("id");

		return idValue;
	}

	public static String generateCurrentUTCTimeStamp() {
		Date date = new Date();
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
		dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
		return dateFormat.format(date);
	}

	public static String generateFutureUTCTimeStamp(int daysToAdd) {
		Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
		calendar.add(Calendar.DAY_OF_YEAR, daysToAdd);

		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
		dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

		return dateFormat.format(calendar.getTime());
	}

	public static String machinespecificationsID() {
		return AdminTestUtil.getmachinespecificationsID(tokenRoleAdmin);
	}

	public static String creteaMachine(String signPublicKey, String publicKey, String name) {
		String token = kernelAuthLib.getTokenByRole("globalAdmin");
		JSONObject requestJson = new JSONObject();
		Response response = null;
		requestJson.put("id", "string");
		requestJson.put("metadata", new JSONObject());
		requestJson.put("requesttime", AdminTestUtil.generateCurrentUTCTimeStamp());
		requestJson.put("version", "string");
		JSONObject request = new JSONObject();
		request.put("id", "123");
		request.put("ipAddress", "192.168.0.424");
		request.put("isActive", true);
		request.put("langCode", getLanguageList().get(0));
		request.put("macAddress", "11111111");
		request.put("machineSpecId", machinespecificationsID());
		request.put("name", name);
		requestJson.put("request", request);
		requestJson.getJSONObject("request").put("serialNum", "FB5962911687");
		requestJson.getJSONObject("request").put("regCenterId", propsKernel.getProperty("regCenterId"));
		requestJson.getJSONObject("request").put("validityDateTime", AdminTestUtil.generateFutureUTCTimeStamp(30));
		requestJson.getJSONObject("request").put("publicKey", publicKey);
		requestJson.getJSONObject("request").put("zoneCode", propsKernel.getProperty("zone"));
		requestJson.getJSONObject("request").put("signPublicKey", signPublicKey);

		response = RestClient.postRequestWithCookie(BaseTestCase.ApplnURI + "/v1/masterdata/machines",
				requestJson.toString(), MediaType.APPLICATION_JSON, MediaType.APPLICATION_JSON, BaseTestCase.COOKIENAME,
				token);
		JSONObject responseJson = new JSONObject(response.asString());
		JSONObject responseobj = responseJson.optJSONObject("response");
		if (responseobj == null) {
			// Typically a duplicate (machine with same name/keys already exists); caller falls back to search
			logger.warn("Create machine failed for name " + name + ": " + responseJson.opt("errors"));
			return null;
		}
		return responseobj.getString("id");
	}

	public static JSONObject findMachineByName(String name) {
		String token = kernelAuthLib.getTokenByRole("globalAdmin");
		JSONObject filter = new JSONObject();
		filter.put("columnName", "name");
		filter.put("type", "equals");
		filter.put("value", name);
		JSONObject pagination = new JSONObject();
		pagination.put("pageStart", 0);
		pagination.put("pageFetch", 10);
		JSONObject request = new JSONObject();
		request.put("filters", new JSONArray().put(filter));
		request.put("sort", new JSONArray());
		request.put("pagination", pagination);
		request.put("languageCode", getLanguageList().get(0));
		JSONObject requestJson = new JSONObject();
		requestJson.put("id", "string");
		requestJson.put("metadata", new JSONObject());
		requestJson.put("requesttime", AdminTestUtil.generateCurrentUTCTimeStamp());
		requestJson.put("version", "string");
		requestJson.put("request", request);

		Response response = RestClient.postRequestWithCookie(BaseTestCase.ApplnURI + "/v1/masterdata/machines/search",
				requestJson.toString(), MediaType.APPLICATION_JSON, MediaType.APPLICATION_JSON, BaseTestCase.COOKIENAME,
				token);
		JSONObject responseobj = new JSONObject(response.asString()).optJSONObject("response");
		if (responseobj == null) {
			return null;
		}
		JSONArray data = responseobj.optJSONArray("data");
		if (data == null) {
			return null;
		}
		for (int i = 0; i < data.length(); i++) {
			JSONObject machine = data.getJSONObject(i);
			if (name.equals(machine.optString("name"))) {
				return machine;
			}
		}
		return null;
	}

	public static void initialize() {
		if (!initialized) {
			ArcConfigManager.init();
			ArcConfigManager.validateRequiredProperties();
			BaseTestCase.initialize();
			// user zone and center mapping
			KeycloakUserManager.createUsers();
			mapUserToZone(BaseTestCase.currentModule + "-" + propsKernel.getProperty("iam-users-to-create"),
					propsKernel.getProperty("zone"));
			mapZone(BaseTestCase.currentModule + "-" + propsKernel.getProperty("iam-users-to-create"));
			mapUserToCenter(BaseTestCase.currentModule + "-" + propsKernel.getProperty("iam-users-to-create"),
					propsKernel.getProperty("regCenterId"));
			mapCenter(BaseTestCase.currentModule + "-" + propsKernel.getProperty("iam-users-to-create"));
			// user zone and center mapping
			KeycloakUserManager.createUsersWithOutDefaultRole();
			mapUserToZone(KeycloakUserManager.onboardUser, propsKernel.getProperty("zone"));
			mapZone(KeycloakUserManager.onboardUser);
			mapUserToCenter(KeycloakUserManager.onboardUser, propsKernel.getProperty("regCenterId"));
			mapCenter(KeycloakUserManager.onboardUser);
			// user zone and center mapping
			KeycloakUserManager.createUsersWithOutSupervisorRole();
			mapUserToZone(BaseTestCase.currentModule + "-" + propsKernel.getProperty("iam-users-to-create-operator"),
					propsKernel.getProperty("zone"));
			mapZone(BaseTestCase.currentModule + "-" + propsKernel.getProperty("iam-users-to-create-operator"));
			mapUserToCenter(BaseTestCase.currentModule + "-" + propsKernel.getProperty("iam-users-to-create-operator"),
					propsKernel.getProperty("regCenterId"));
			mapCenter(BaseTestCase.currentModule + "-" + propsKernel.getProperty("iam-users-to-create-operator"));
			// user zone and center mapping
			KeycloakUserManager.createOnboardingUser();
			mapUserToZone(BaseTestCase.currentModule + "-" + propsKernel.getProperty("iam-users-to-create-onboarder"),
					propsKernel.getProperty("zone"));
			mapZone(BaseTestCase.currentModule + "-" + propsKernel.getProperty("iam-users-to-create-onboarder"));
			mapUserToCenter(BaseTestCase.currentModule + "-" + propsKernel.getProperty("iam-users-to-create-onboarder"),
					propsKernel.getProperty("regCenterId"));
			mapCenter(BaseTestCase.currentModule + "-" + propsKernel.getProperty("iam-users-to-create-onboarder"));
			// user zone and center mapping
			KeycloakUserManager.createUserForDifferentCenter();
			mapUserToZone(BaseTestCase.currentModule + "-" + propsKernel.getProperty("iam-users-to-create-differentCenterUser"),
					propsKernel.getProperty("zone"));
			mapZone(BaseTestCase.currentModule + "-" + propsKernel.getProperty("iam-users-to-create-differentCenterUser"));
			mapUserToCenter(BaseTestCase.currentModule + "-" + propsKernel.getProperty("iam-users-to-create-differentCenterUser"),
					propsKernel.getProperty("diffRegCenterId"));
			mapCenter(BaseTestCase.currentModule + "-" + propsKernel.getProperty("iam-users-to-create-differentCenterUser"));
			initialized = true;
		}
	}

	@SuppressWarnings("unchecked")
	public static void mapUserToZone(String user, String zone) {
		String token = kernelAuthLib.getTokenByRole("globalAdmin");
		String url = ApplnURI + propsKernel.getProperty("zoneMappingUrl");
		org.json.simple.JSONObject actualrequest = getRequestJson(zoneMappingRequest);
		JSONObject request = new JSONObject();
		request.put("zoneCode", zone);
		request.put("userId", user);
		request.put("langCode", getLanguageList().get(0));
		request.put("isActive", "true");
		actualrequest.put("request", request);
		logger.info(actualrequest);
		Response response = RestClient.postReqestWithCookiesAndBody(url, actualrequest.toString(), token,
				"postrequest");
		logger.info(user + "Mapped to" + zone + "Zone");
		logger.info(response.getBody().asString());
	}

	public static List<String> getLanguageList() {
		logger.info("We have created a Config Manager. Beginning to read properties!");

		environment = ArcConfigManager.getiam_apienvuser();
		logger.info("Environemnt is  ==== :" + environment);
		ApplnURI = ArcConfigManager.getiam_apiinternalendpoint();
		logger.info("Application URI ======" + ApplnURI);

		logger.info("Configs from properties file are set.");
		if (!languageList.isEmpty()) {
			return languageList;
		}
		String url = ApplnURI + props.getProperty("preregLoginConfigUrl");
		Response response = RestClient.getRequest(url, MediaType.APPLICATION_JSON, MediaType.APPLICATION_JSON);
		org.json.JSONObject responseJson = new org.json.JSONObject(response.asString());
		org.json.JSONObject responseValue = (org.json.JSONObject) responseJson.get("response");
		String mandatoryLanguage = (String) responseValue.get("mosip.mandatory-languages");

		languageList.add(mandatoryLanguage);
		languageList.addAll(Arrays.asList(((String) responseValue.get("mosip.optional-languages")).split(",")));

		return languageList;
	}

	public static void mapZone(String user) {
		String token = kernelAuthLib.getTokenByRole("globalAdmin");
		String url = ApplnURI + propsKernel.getProperty("zoneMappingActivateUrl");
		HashMap<String, String> map = new HashMap<String, String>();
		map.put("isActive", "true");
		map.put("userId", user);
		Response response = RestClient.patchRequestWithCookieAndQueryParm(url, map, MediaType.APPLICATION_JSON,
				MediaType.APPLICATION_JSON, "Authorization", token);
		logger.info(response);
	}

	public static void mapUserToCenter(String user, String center) {
		String token = kernelAuthLib.getTokenByRole("globalAdmin");
		JSONObject requestJson = new JSONObject();
		Response response = null;
		requestJson.put("id", "string");
		requestJson.put("metadata", new JSONObject());
		requestJson.put("requesttime", AdminTestUtil.generateCurrentUTCTimeStamp());
		requestJson.put("version", "string");
		JSONObject request = new JSONObject();
		request.put("id", user);
		request.put("name", "automation");
		request.put("isActive", true);
		request.put("langCode", getLanguageList().get(0));
		request.put("statusCode", "active");
		request.put("regCenterId", center);
		requestJson.put("request", request);

		response = RestClient.postRequestWithCookie(BaseTestCase.ApplnURI + "/v1/masterdata/usercentermapping",
				requestJson.toString(), MediaType.APPLICATION_JSON, MediaType.APPLICATION_JSON, BaseTestCase.COOKIENAME,
				token);
		JSONObject responseJson = new JSONObject(response.asString());
		System.out.println("responseJson = " + responseJson);
	}

	public static void sendOtp(String userId, String langCode) {
		String token = kernelAuthLib.getTokenByRole("globalAdmin");
		JSONObject requestJson = new JSONObject();
		requestJson.put("id", "mosip.pre-registration.login.sendotp");
		requestJson.put("version", "1.0");
		requestJson.put("requesttime", AdminTestUtil.generateCurrentUTCTimeStamp());
		JSONObject innerRequest = new JSONObject();
		innerRequest.put("userId", userId);
		innerRequest.put("langCode", langCode);
		requestJson.put("request", innerRequest);
		Response response = RestClient.postRequestWithCookie(
				BaseTestCase.ApplnURI + "/preregistration/v1/login/sendOtp/langcode", requestJson.toString(),
				MediaType.APPLICATION_JSON, MediaType.APPLICATION_JSON, BaseTestCase.COOKIENAME, token);
		JSONObject responseJson = new JSONObject(response.asString());
		System.out.println("Response JSON = " + responseJson);
		JSONObject responseBody = responseJson.optJSONObject("response");
		if (responseBody != null && "success".equalsIgnoreCase(responseBody.optString("status"))) {
			System.out.println("OTP request sent successfully.");
		} else {
			throw new RuntimeException("OTP request failed. Response: " + responseJson.toString());
		}
	}

	public static Response validateOtp(String userId, String otp) {
		String token = kernelAuthLib.getTokenByRole("globalAdmin");
		JSONObject requestJson = new JSONObject();
		requestJson.put("id", "mosip.pre-registration.login.useridotp");
		requestJson.put("version", "1.0");
		requestJson.put("requesttime", AdminTestUtil.generateCurrentUTCTimeStamp());

		JSONObject innerRequest = new JSONObject();
		innerRequest.put("userId", userId);
		innerRequest.put("otp", otp);
		requestJson.put("request", innerRequest);
		Response response = RestClient.postRequestWithCookie(
				BaseTestCase.ApplnURI + "/preregistration/v1/login/validateOtp", requestJson.toString(),
				MediaType.APPLICATION_JSON, MediaType.APPLICATION_JSON, BaseTestCase.COOKIENAME, token);

		if (response == null) {
			throw new RuntimeException("No response from validateOtp API");
		}

		int statusCode = response.getStatusCode();
		if (statusCode < 200 || statusCode >= 300) {
			throw new RuntimeException(
					"HTTP error from validateOtp API. Status: " + statusCode + " Body: " + response.asString());
		}

		JSONObject responseJson;
		try {
			responseJson = new JSONObject(response.asString());
		} catch (Exception e) {
			throw new RuntimeException("Invalid JSON returned from validateOtp API: " + response.asString(), e);
		}
		JSONObject responseBody = responseJson.optJSONObject("response");
		if (responseBody != null && "success".equalsIgnoreCase(responseBody.optString("status"))) {
			System.out.println("OTP validation successful.");
			return response;
		} else {
			throw new RuntimeException("OTP validation failed. Response: " + responseJson.toString());
		}
	}

	public static String createPreRegistration(String userId, String age) {
		String token = kernelAuthLib.getTokenByRole("globalAdmin");

		// Generate base prereg JSON (as String)
		String baseJson = io.mosip.testrig.apirig.utils.AdminTestUtil.generateHbsForPrereg(false);

		// Parse into JSONObject
		JSONObject requestJson = new JSONObject(baseJson);

		// Faker for dynamic values
		Faker faker = new Faker();
		String randomName = faker.name().fullName();
		String address1 = faker.address().streetAddress();
		String address2 = faker.address().secondaryAddress();
		String address3 = faker.address().buildingNumber();
		String phone = faker.number().digits(10);
		String email = faker.internet().emailAddress();
		int ageInt;
		String category;
		try {
			ageInt = Integer.parseInt(age);
			category = (ageInt < 6) ? "infant" : (ageInt < 18) ? "minor" : "adult";
		} catch (NumberFormatException e) {
			category = age.toLowerCase();
			switch (category) {
			case "infant":
				ageInt = 2;
				break;
			case "minor":
				ageInt = 10;
				break;
			default:
				ageInt = 25;
				category = "adult";
				break;
			}
		}

		String dob = LocalDate.now().minusYears(ageInt).format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));

		// Navigate to identity node
		JSONObject request = requestJson.getJSONObject("request");
		JSONObject identity = request.getJSONObject("demographicDetails").getJSONObject("identity");

		// Fill only if empty or placeholder
		if (identity.optJSONArray("fullName") != null) {
			for (int i = 0; i < identity.getJSONArray("fullName").length(); i++) {
				identity.getJSONArray("fullName").getJSONObject(i).put("value", randomName);
			}
		}

		if (isPlaceholder(identity, "dateOfBirth")) {
			identity.put("dateOfBirth", dob);
		}

		if (isPlaceholder(identity, "phone")) {
			identity.put("phone", phone);
		}

		identity.put("email", (userId != null && !userId.isEmpty()) ? userId : email);

		if (identity.optJSONArray("addressLine1") != null) {
			for (int i = 0; i < identity.getJSONArray("addressLine1").length(); i++) {
				identity.getJSONArray("addressLine1").getJSONObject(i).put("value", address1);
			}
		}

		if (identity.optJSONArray("addressLine2") != null) {
			for (int i = 0; i < identity.getJSONArray("addressLine2").length(); i++) {
				identity.getJSONArray("addressLine2").getJSONObject(i).put("value", address2);
			}
		}

		if (identity.optJSONArray("addressLine3") != null) {
			for (int i = 0; i < identity.getJSONArray("addressLine3").length(); i++) {
				identity.getJSONArray("addressLine3").getJSONObject(i).put("value", address3);
			}
		}

		if (isPlaceholder(identity, "postalCode")) {
			identity.put("postalCode", propsKernel.getProperty("regCenterId"));
		}

		// Replace placeholders for langCode, id, and version
		if (request.has("langCode") && request.getString("langCode").contains("{{")) {
			request.put("langCode", "eng");
		}
		if (requestJson.has("id") && requestJson.getString("id").contains("{{")) {
			requestJson.put("id", "mosip.pre-registration.demographic.create");
		}
		if (requestJson.has("version") && requestJson.getString("version").contains("{{")) {
			requestJson.put("version", "1.0");
		}

		// update requesttime
		requestJson.put("requesttime", AdminTestUtil.generateCurrentUTCTimeStamp());

		// Hit API
		Response response = RestClient.postRequestWithCookie(
				BaseTestCase.ApplnURI + "/preregistration/v1/applications/prereg", requestJson.toString(),
				MediaType.APPLICATION_JSON, MediaType.APPLICATION_JSON, BaseTestCase.COOKIENAME, token);

		String preRegId = null;
		JSONObject responseJson = new JSONObject(response.asString());
		JSONObject responseBody = responseJson.optJSONObject("response");
		if (responseBody != null && responseBody.has("preRegistrationId")) {
			preRegId = responseBody.getString("preRegistrationId");
			System.out.println("preRegistrationId = " + preRegId);
		} else {
			throw new RuntimeException("preRegistrationId not found in response: " + responseJson.toString());
		}
		return preRegId;
	}

	private static boolean isPlaceholder(JSONObject identity, String key) {
		if (!identity.has(key)) {
			return true;
		}
		String value = identity.get(key).toString();
		return value.contains("{{") || value.matches(".*\\$[A-Za-z_]+\\$.*");
	}

	public static String getPreRegistrationFlow(String age) {
		Faker faker = new Faker();
		String userId = faker.internet().emailAddress();
		sendOtp(userId, TestDataReader.readData("language"));
		validateOtp(userId, NotificationListener.getOtp(userId));
		String preRegId = createPreRegistration(userId, age);
		return preRegId;
	}

	public static void mapCenter(String user) {
		String token = kernelAuthLib.getTokenByRole("globalAdmin");
		String url = ApplnURI + "/v1/masterdata/usercentermapping";
		HashMap<String, String> map = new HashMap<String, String>();
		map.put("isActive", "true");
		map.put("id", user);
		Response response = RestClient.patchRequestWithCookieAndQueryParm(url, map, MediaType.APPLICATION_JSON,
				MediaType.APPLICATION_JSON, "Authorization", token);
		logger.info(response);
	}

	public static String createOrFindMachine(String signPublicKey, String publicKey, String name) {
		String id = creteaMachine(signPublicKey, publicKey, name);
		if (id != null) {
			return id;
		}
		JSONObject existing = findMachineByName(name);
		if (existing != null && !existing.optString("id").isEmpty()) {
			logger.info("Machine " + name + " already exists with id " + existing.optString("id") + "; reusing it");
			return existing.optString("id");
		}
		throw new IllegalStateException("Could not create or find machine with name " + name);
	}

		public static String getCenterZoneCode(String centerId) {
		String token = kernelAuthLib.getTokenByRole("globalAdmin");
		String url = ApplnURI + "/v1/masterdata/registrationcenters/" + centerId + "/" + getLanguageList().get(0);
		Response response = RestClient.getRequestWithCookie(url, MediaType.APPLICATION_JSON,
				MediaType.APPLICATION_JSON, BaseTestCase.COOKIENAME, token);
		JSONObject responseobj = new JSONObject(response.asString()).optJSONObject("response");
		JSONArray centers = responseobj == null ? null : responseobj.optJSONArray("registrationCenters");
		if (centers == null || centers.length() == 0) {
			return null;
		}
		return centers.getJSONObject(0).optString("zoneCode", null);
	}

	public static String createRemapCenterUser(String centerId) {
		String zoneCode = getCenterZoneCode(centerId);
		if (zoneCode == null) {
			throw new IllegalStateException("Registration center " + centerId + " not found on the server");
		}
		String user = KeycloakUserManager.createRemapUser();
		mapUserToZone(user, zoneCode);
		mapZone(user);
		mapUserToCenter(user, centerId);
		mapCenter(user);
		logger.info(user + " mapped to center " + centerId + " (zone " + zoneCode + ")");
		return user;
	}

	public static String updateMachineCenter(String machineName, String newCenterId, String signPublicKey,
			String publicKey) {
		JSONObject machine = findMachineByName(machineName);
		if (machine == null) {
			throw new IllegalStateException("Machine " + machineName + " not found on the server");
		}
		String zoneCode = getCenterZoneCode(newCenterId);
		if (zoneCode == null) {
			throw new IllegalStateException("Registration center " + newCenterId + " not found on the server");
		}

		JSONObject request = new JSONObject();
		request.put("id", machine.optString("id"));
		request.put("name", machineName);
		request.put("serialNum", machine.optString("serialNum"));
		request.put("macAddress", machine.optString("macAddress"));
		request.put("ipAddress", machine.optString("ipAddress"));
		request.put("machineSpecId", machine.optString("machineSpecId"));
		request.put("langCode", machine.optString("langCode", getLanguageList().get(0)));
		request.put("isActive", true);
		request.put("validityDateTime", AdminTestUtil.generateFutureUTCTimeStamp(30));
		request.put("publicKey", machine.optString("publicKey", publicKey));
		request.put("signPublicKey", machine.optString("signPublicKey", signPublicKey));
		request.put("regCenterId", newCenterId);
		request.put("zoneCode", zoneCode);
		JSONObject requestJson = new JSONObject();
		requestJson.put("id", "string");
		requestJson.put("metadata", new JSONObject());
		requestJson.put("requesttime", AdminTestUtil.generateCurrentUTCTimeStamp());
		requestJson.put("version", "string");
		requestJson.put("request", request);

		String token = kernelAuthLib.getTokenByRole("globalAdmin");
		Response response = RestClient.putRequestWithCookie(ApplnURI + "/v1/masterdata/machines",
				requestJson.toString(), MediaType.APPLICATION_JSON, MediaType.APPLICATION_JSON, BaseTestCase.COOKIENAME,
				token);
		JSONObject responseJson = new JSONObject(response.asString());
		JSONObject responseobj = responseJson.optJSONObject("response");
		if (responseobj == null) {
			throw new IllegalStateException("Remapping machine " + machineName + " to center " + newCenterId
					+ " failed: " + responseJson.opt("errors"));
		}
		logger.info("Machine " + machineName + " remapped to center " + newCenterId + " (zone " + zoneCode + ")");
		return responseobj.optString("regCenterId");
	}

	public static String activateMachine(String id) {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("Machine id is required to activate a machine");
		}
		String token = kernelAuthLib.getTokenByRole("globalAdmin");
		String url = ApplnURI + "/v1/masterdata/machines";
		HashMap<String, String> map = new HashMap<String, String>();
		map.put("isActive", "true");
		map.put("id", id);
		Response response = RestClient.patchRequestWithCookieAndQueryParm(url, map, MediaType.APPLICATION_JSON,
				MediaType.APPLICATION_JSON, "Authorization", token);
		logger.info(response);
		JSONObject responseJson = new JSONObject(response.asString());
		JSONObject responseobj = responseJson.optJSONObject("response");
		if (responseobj == null) {
			throw new IllegalStateException("Activating machine " + id + " failed: " + responseJson.opt("errors"));
		}
		return responseobj.getString("status");
	}

	private static final Logger LOG = Logger.getLogger(AdminTestUtil.class);
	private static final List<String> knownIssues = new ArrayList<>();

	static {
		try (InputStream is = AdminTestUtil.class.getClassLoader().getResourceAsStream("config/knownIssues.txt")) {

			if (is == null) {
				LOG.warn("knownIssues.txt not found in classpath");
			} else {
				try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
					String line;
					while ((line = br.readLine()) != null) {
						if (!line.trim().isEmpty()) {
							knownIssues.add(line.trim());
						}
					}
				}
				LOG.info("Known Issues Loaded: " + knownIssues);
			}

		} catch (Exception e) {
			LOG.warn("Error while loading knownIssues.txt", e);
		}
	}

	public static List<String> getKnownIssues() {
		return knownIssues;
	}

}