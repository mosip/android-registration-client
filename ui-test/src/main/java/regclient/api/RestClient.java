package regclient.api;

import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.log4testng.Logger;

import static io.restassured.RestAssured.given;

import java.util.HashMap;
import java.util.Map;

public class RestClient {
	public static String ZONECODE;
	private static final Logger RESTCLIENT_LOGGER = Logger.getLogger(RestClient.class);
	private static final RestAssuredConfig config = RestAssured.config()
			.httpClient(HttpClientConfig.httpClientConfig().setParam("http.connection.timeout", 500000)
					.setParam("http.socket.timeout", 500000).setParam("http.connection-manager.timeout", 500000));




	public static Response getRequest(String url, String contentHeader, String acceptHeader) {
		RESTCLIENT_LOGGER.info("RESSURED: Sending a GET request to " + url);
		Response getResponse = given().config(config).relaxedHTTPSValidation().log().all().when().get(url).then().log()
				.all().extract().response();
		RESTCLIENT_LOGGER.info("REST-ASSURED: The response from the request is: " + getResponse.asString());
		RESTCLIENT_LOGGER.info("REST-ASSURED: The response Time is: " + getResponse.time());
		return getResponse;
	}

	public static Response getRequestWithCookie(String url, String contentHeader, String acceptHeader,
			String cookieName, String cookieValue) {
		RESTCLIENT_LOGGER.info("REST-ASSURED: Sending a GET request to " + url);
		Response getResponse = given().config(config).relaxedHTTPSValidation().cookie(cookieName, cookieValue).log()
				.all().when().get(url).then().log().all().extract().response();
		RESTCLIENT_LOGGER.info("REST-ASSURED: The response from the request is: " + getResponse.asString());
		RESTCLIENT_LOGGER.info("REST-ASSURED: The response Time is: " + getResponse.time());
		return getResponse;
	}

	public static Response postRequestWithCookie(String url, Object body, String contentHeader, String acceptHeader,
			String cookieName, String cookieValue) {
		RESTCLIENT_LOGGER.info("REST-ASSURED: Sending a POST request to " + url);
		Response postResponse = given().config(config).relaxedHTTPSValidation().body(body).contentType(contentHeader)
				.cookie(cookieName, cookieValue).accept(acceptHeader).log().all().when().post(url).then().log().all()
				.extract().response();
		RESTCLIENT_LOGGER.info("REST-ASSURED: The response from the request is: " + postResponse.asString());
		RESTCLIENT_LOGGER.info("REST-ASSURED: The response Time is: " + postResponse.time());
		return postResponse;
	}
	public static Response putRequestWithCookie(String url, Object body, String contentHeader, String acceptHeader,
			String cookieName, String cookieValue) {
		RESTCLIENT_LOGGER.info("REST-ASSURED: Sending a PUT request to " + url);
		Response putResponse = given().config(config).relaxedHTTPSValidation().body(body).contentType(contentHeader)
				.cookie(cookieName, cookieValue).accept(acceptHeader).log().all().when().put(url).then().log().all()
				.extract().response();
		RESTCLIENT_LOGGER.info("REST-ASSURED: The response from the request is: " + putResponse.asString());
		return putResponse;
	}

	// Form-encoded POST (e.g. Keycloak token). No .log().all(): the form carries client secrets and passwords
	public static Response postRequestWithFormParams(String url, Map<String, String> formParams) {
		RESTCLIENT_LOGGER.info("REST-ASSURED: Sending a form POST request to " + url);
		Response postResponse = given().config(config).relaxedHTTPSValidation()
				.contentType(ContentType.URLENC).formParams(formParams).when().post(url);
		RESTCLIENT_LOGGER.info("REST-ASSURED: Form POST status " + postResponse.getStatusCode() + " in "
				+ postResponse.time() + " ms");
		return postResponse;
	}

	public static Response getRequestWithCookieNoLog(String url, String contentHeader, String acceptHeader,
			String cookieName, String cookieValue) {
		RESTCLIENT_LOGGER.info("REST-ASSURED: Sending a GET request to " + url);
		Response getResponse = given().config(config).relaxedHTTPSValidation().contentType(contentHeader)
				.accept(acceptHeader).cookie(cookieName, cookieValue).when().get(url);
		RESTCLIENT_LOGGER.info("REST-ASSURED: GET status " + getResponse.getStatusCode() + " in "
				+ getResponse.time() + " ms");
		return getResponse;
	}

	public static Response postRequestWithCookieNoLog(String url, Object body, String contentHeader,
			String acceptHeader, String cookieName, String cookieValue) {
		RESTCLIENT_LOGGER.info("REST-ASSURED: Sending a POST request to " + url);
		Response postResponse = given().config(config).relaxedHTTPSValidation().body(body).contentType(contentHeader)
				.accept(acceptHeader).cookie(cookieName, cookieValue).when().post(url);
		RESTCLIENT_LOGGER.info("REST-ASSURED: POST status " + postResponse.getStatusCode() + " in "
				+ postResponse.time() + " ms");
		return postResponse;
	}

//	
	public static Response postReqestWithCookiesAndBody(String url, String body, String token, String opsToLog) {
		Response posttResponse = null;
		if (ArcConfigManager.IsDebugEnabled()) {
			posttResponse = given().relaxedHTTPSValidation().body(body).contentType("application/json")
					.accept("*/*").log().all().when().cookie("Authorization", token).post(url).then().log().all()
					.extract().response();
		} else {
			posttResponse = given().relaxedHTTPSValidation().body(body).contentType("application/json")
					.accept("*/*").when().cookie("Authorization", token).post(url).then().extract().response();
		}
		//GlobalMethods.ReportRequestAndResponse("", "", url, body, posttResponse.getBody().asString());
		return posttResponse;
	}
	
	
	public static Response patchRequestWithCookieAndQueryParm(String url, HashMap<String, String> body,
			String contentHeader, String acceptHeader, String cookieName, String cookieValue) {
		RESTCLIENT_LOGGER.info("REST-ASSURED: Sending a PATCH request to " + url);
		Response postResponse = given().config(config).relaxedHTTPSValidation().queryParams(body)
				.contentType(contentHeader).cookie(cookieName, cookieValue).accept(acceptHeader).log().all().when()
				.patch(url).then().log().all().extract().response();
		RESTCLIENT_LOGGER.info(postResponse.asString());
		RESTCLIENT_LOGGER.info(postResponse.time());
		return postResponse;
	}
	
	public static Response getRequestWithCookieAndQueryParm(String url, HashMap<String, String> body,
			String contentHeader, String acceptHeader, String cookieName, String cookieValue) {
		RESTCLIENT_LOGGER.info("REST-ASSURED: Sending a get request to " + url);
		Response postResponse = given().config(config).relaxedHTTPSValidation().queryParams(body)
				.contentType(contentHeader).cookie(cookieName, cookieValue).accept(acceptHeader).log().all().when()
				.get(url).then().log().all().extract().response();
		RESTCLIENT_LOGGER.info(postResponse.asString());
		RESTCLIENT_LOGGER.info(postResponse.time());
		return postResponse;
	}
	
	public static Response getRequestWithCookieAndPathParm(String url, Map<String, String> body, String contentHeader,
			String acceptHeader, String cookieName, String cookieValue) {
		Response getResponse;
		JSONObject responseJson = null;

			RESTCLIENT_LOGGER.info("REST-ASSURED: Sending a GET request to " + url);
			
			getResponse = given().config(config).relaxedHTTPSValidation().pathParams(body)
					.cookie(cookieName, cookieValue).log().all().when().get(url).then().log().all().extract()
					.response();
			
			RESTCLIENT_LOGGER.info( getResponse.asString());
			RESTCLIENT_LOGGER.info( getResponse.time());
			responseJson = new JSONObject(getResponse.getBody().asString());
			if(responseJson.has("response")) {
				org.json.JSONArray responseArray = responseJson.getJSONArray("response");
			 ZONECODE = getZoneCode (responseArray,"code");
				RESTCLIENT_LOGGER.info( ZONECODE);
				
			}
			

		return getResponse;
	}
	
	static String getZoneCode(JSONArray responseArray, String code) {
		String  ZoneCode="";
	
		for (int i = 0; i < responseArray.length(); i++) {
			ZoneCode = responseArray.getJSONObject(i).getString("code");
		}
		
		return ZoneCode;
	}
}