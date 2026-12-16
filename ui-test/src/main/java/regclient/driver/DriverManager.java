package regclient.driver;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import regclient.utils.CapabilitiesReader;
import regclient.utils.PropertiesReader;

import org.openqa.selenium.remote.DesiredCapabilities;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class DriverManager {
	private static ThreadLocal<AppiumDriver> appiumDriver = new ThreadLocal<>();
	private static AppiumDriverLocalService service = null;
	private static final int MAX_SESSION_ATTEMPTS = 2;
	private static final long ADB_TIMEOUT_SECONDS = 30;
	private static final Logger logger = LoggerFactory.getLogger(DriverManager.class);

	private static AppiumDriver getAndroidDriver() {
		DesiredCapabilities desiredCapabilities = CapabilitiesReader.getDesiredCapabilities("androidDevice",
				"/DesiredCapabilities.json");
		if (service == null) {
			throw new IllegalStateException("Appium service not started. Call startAppiumServer() first.");
		}
		String udid = String.valueOf(desiredCapabilities.getCapability("appium:udid"));

		RuntimeException lastFailure = null;
		for (int attempt = 1; attempt <= MAX_SESSION_ATTEMPTS; attempt++) {
			prepareDeviceForSession(udid);
			try {
				appiumDriver.set(new AndroidDriver(service.getUrl(), desiredCapabilities));
				return appiumDriver.get();
			} catch (RuntimeException e) {
				lastFailure = e;
				if (attempt < MAX_SESSION_ATTEMPTS) {
					logger.warn("Appium session creation failed (attempt {}/{}), cleaning up device state and retrying: {}",
							attempt, MAX_SESSION_ATTEMPTS, e.getMessage());
				}
			}
		}
		throw lastFailure;
	}

	private static void prepareDeviceForSession(String udid) {
		runAdbQuietly(udid, "shell", "am", "force-stop", "io.appium.uiautomator2.server.test");
		runAdbQuietly(udid, "shell", "am", "force-stop", "io.appium.uiautomator2.server");
		runAdbQuietly(udid, "shell", "am", "force-stop", "io.appium.settings");
		runAdbQuietly(udid, "forward", "--remove-all");
		runAdbQuietly(udid, "shell", "input", "keyevent", "224"); // KEYCODE_WAKEUP
		runAdbQuietly(udid, "shell", "wm", "dismiss-keyguard");
		try {
			Thread.sleep(2000);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	private static void runAdbQuietly(String udid, String... args) {
		try {
			List<String> command = new ArrayList<>(Arrays.asList("adb", "-s", udid));
			command.addAll(Arrays.asList(args));
			Process process = new ProcessBuilder(command).start();
			if (!process.waitFor(ADB_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
				process.destroyForcibly();
				logger.warn("Device cleanup step timed out after {}s (continuing anyway): adb {}", ADB_TIMEOUT_SECONDS,
						String.join(" ", args));
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		} catch (Exception e) {
			logger.warn("Device cleanup step failed (continuing anyway): adb {}", String.join(" ", args), e);
		}
	}

	public static AppiumDriver getDriver() throws MalformedURLException, InterruptedException {
		AppiumDriver existing = appiumDriver.get();
		if (isSessionAlive(existing)) {
			logger.info("Reusing existing Appium session {}", existing.getSessionId());
			return existing;
		}
		return getAndroidDriver();
	}

	public static boolean isSessionAlive(AppiumDriver driver) {
		if (driver == null || driver.getSessionId() == null) {
			return false;
		}
		try {
			driver.manage().window().getSize();
			return true;
		} catch (RuntimeException e) {
			logger.warn("Appium session {} is no longer usable: {}", driver.getSessionId(), e.getMessage());
			return false;
		}
	}

	public static void startAppiumServer() {
		if (service != null && service.isRunning()) {
			return;
		}
		PropertiesReader propertiesReader = new PropertiesReader();
		String ipAddress = System.getProperty("ipAddress") != null ? System.getProperty("ipAddress")
				: propertiesReader.getIpAddress();
		AppiumServiceBuilder builder = new AppiumServiceBuilder()
				.withAppiumJS(new File(propertiesReader.getAppiumServerExecutable()))
				.usingDriverExecutable(new File(propertiesReader.getNodePath())).withIPAddress(ipAddress)
				.usingAnyFreePort().withArgument(GeneralServerFlag.LOCAL_TIMEZONE)
				.withArgument(() -> "--allow-insecure", "chromedriver_autodownload");
		service = AppiumDriverLocalService.buildService(builder);
		service.start();
	}

	public static void stopAppiumServer() {
		if (service != null)
			service.stop();
	}
}
