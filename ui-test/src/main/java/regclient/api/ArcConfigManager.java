package regclient.api;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.lang.NumberFormatException;

import org.apache.log4j.Level;
import org.apache.log4j.Logger;

import io.mosip.testrig.apirig.utils.ConfigManager;
import regclient.utils.TestRunner;

public class ArcConfigManager extends io.mosip.testrig.apirig.utils.ConfigManager {

	private static final Logger LOGGER = Logger.getLogger(ArcConfigManager.class);

	public static void init() {
		Logger configManagerLogger = Logger.getLogger(ConfigManager.class);
		configManagerLogger.setLevel(Level.WARN);

		Map<String, Object> moduleSpecificPropertiesMap = new HashMap<>();
		File runtimeKernel = new File(TestRunner.getResourcePath() + "/config/Kernel.properties");
		if (runtimeKernel.isFile()) {
			Properties kernelProps = new Properties();
			try (InputStream in = new FileInputStream(runtimeKernel)) {
				kernelProps.load(in);
			} catch (IOException e) {
				throw new RuntimeException("Failed to load " + runtimeKernel.getAbsolutePath(), e);
			}
			for (String key : kernelProps.stringPropertyNames()) {
				moduleSpecificPropertiesMap.put(key, kernelProps.getProperty(key));
			}
		}
		// Load scope specific properties
		try {
			Properties configProps = new Properties();
			try (InputStream inputStream = ArcConfigManager.class.getClassLoader()
					.getResourceAsStream("config.properties")) {
				if (inputStream == null) {
					LOGGER.error("config.properties resource not found in classpath");
					throw new FileNotFoundException("config.properties not found");
				}
				configProps.load(inputStream);
				LOGGER.info("Config properties loaded successfully.");
			} catch (IOException e) {
				LOGGER.error("Failed to load config.properties", e);
				throw new RuntimeException("Failed to load config.properties file", e);
			}

			// Convert Properties to Map and add to moduleSpecificPropertiesMap
			for (String key : configProps.stringPropertyNames()) {
				moduleSpecificPropertiesMap.put(key, configProps.getProperty(key));
			}
		} catch (Exception e) {
			LOGGER.error(e.getMessage());
		}
		// Add module specific properties as well.
		init(moduleSpecificPropertiesMap);
	}

	public static String getDbUrl() {
		return getProperty("db-server-es", "");
	}

	public static String getDbUser() {
		return getProperty("db-su-user", "");
	}

	public static String getDbPassword() {
		return getProperty("postgres-password", "");
	}

	public static String getDbSchema() {
		return getProperty("es_db_schema", "");
	}
	
	public static String getIAMUsersToCreateOperator() {
		return getProperty("iam-users-to-create-operator", "");
	}
	
	public static String getIAMUsersToCreateOnboarder() {
		return getProperty("iam-users-to-create-onboarder", "");
	}
	
	public static String getIAMUsersToCreateDifferentCenterUser(){
		return getProperty("iam-users-to-create-differentCenterUser", "");
	}
	
	public static String getiam_apienvuser() {
		return getProperty("apiEnvUser", "");
	}

	public static String getiam_apiinternalendpoint() {
		return getProperty("apiInternalEndPoint", "");
	}

	public static String getKeycloakTokenUrl() {
		return getProperty("keycloakTokenUrl", "").trim();
	}

	public static String getProperty(String key, String defaultValue) {
		String value = propertiesMap.get(key) == null ? "" : propertiesMap.get(key).toString();
		return (value != null && !value.trim().isEmpty()) ? value : defaultValue;
	}

	// For values that must come from a properties file, so a missing key fails with its name
	public static String getRequiredProperty(String key) {
		String value = getProperty(key, "").trim();
		if (value.isEmpty()) {
			throw new IllegalStateException("Missing required property: " + key);
		}
		return value;
	}

	/** Reads a wait, in seconds, from the properties. */
	public static Duration getWait(String key) {
		return Duration.ofSeconds(Long.parseLong(getRequiredProperty(key)));
	}

	public static int getWaitSeconds(String key) {
		return (int) getWait(key).getSeconds();
	}

	public static int getTimeout() {
		try {
			return Integer.parseInt(getProperty("explicitWaitTimeout", "10"));
		} catch (NumberFormatException e) {
			LOGGER.error("Invalid explicitWaitTimeout value in config.properties. Using default 10 seconds.");
			return 10;
		}
	}

	// Fail fast with a readable message instead of "Target host is not specified" from the HTTP client
	public static void validateRequiredProperties() {
		String[] requiredKeys = { "apiInternalEndPoint", "keycloak-external-url" };
		StringBuilder missing = new StringBuilder();
		for (String key : requiredKeys) {
			if (getProperty(key, "").trim().isEmpty()) {
				missing.append(missing.length() == 0 ? "" : ", ").append(key);
			}
		}
		if (missing.length() > 0) {
			throw new IllegalStateException("Missing required properties in config/Kernel.properties: " + missing
					+ " (e.g. apiInternalEndPoint=https://api-internal.<env>.mosip.net, keycloak-external-url=https://iam.<env>.mosip.net)");
		}
	}

	public static String getIAMUrl() {
		return getProperty("keycloak-external-url", "") + "/auth";
	}

	public static String getSignupPortalUrl() {
		return getProperty("signup.portal.url", "");
	}

	public static String getIAMUsersPassword() {
		return getProperty("iam-users-password", "");
	}

	public static String getEnv() {
		return getProperty("db-server", "");
	}

	public static String getSmtpUrl() {
		return getProperty("smtp.url", "");
	}

	public static String getHealthPortalUrl() {
		return getProperty("baseurl", "");
	}

	public static String gettestcases() {
		return getProperty("regclientScenariosToExecute", "");
	}
	
	public static String getRolesForOperatorUser() { 
		return getProperty("rolesForOperator", "");
	}
	
	public static String getRolesForOnboardUser() { 
		return getProperty("rolesForOnboarder", "");
	}
}