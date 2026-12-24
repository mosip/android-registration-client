package regclient.androidTestCases;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

import java.time.Duration;

import org.json.JSONObject;
import org.openqa.selenium.TimeoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.SkipException;
import org.testng.annotations.Test;

import regclient.BaseTest.AndroidBaseTest;
import regclient.api.AdminTestUtil;
import regclient.api.ArcConfigManager;
import regclient.api.BaseTestCase;
import regclient.api.KeycloakUserManager;
import regclient.page.BasePage;
import regclient.pages.english.LoginPageEnglish;
import regclient.pages.english.LoginPageEnglish.InitialSyncResult;
import regclient.pages.english.RegistrationTasksPageEnglish;

public class InitialSetup extends AndroidBaseTest {

	private static final Logger logger = LoggerFactory.getLogger(InitialSetup.class);

	private static final String MACHINE_ACTIVATED = "Status updated successfully for machine";

	private static boolean machineAlreadyAdded = false;
	private static boolean machineSetupFailed = false;
	private static String machineOnOtherCenter = null;

	@Test(priority = 0, description = "Add machine details")
	public void addMachineDetails() {
		try {
			addMachine();
		} catch (SkipException e) {
			throw e;
		} catch (RuntimeException | AssertionError e) {
			machineSetupFailed = true;
			throw e;
		}
	}

	private void addMachine() {
		LoginPageEnglish loginPage = new LoginPageEnglish(driver);
		assertTrue(loginPage.isWelcomeMessageInSelectedLanguageDisplayed(),
				"verify if the welcome msg in selected language displayed");

		String machineName = copyMachineDetailsFromDevice(loginPage);
		if (machineName != null) {
			JSONObject existing = AdminTestUtil.findMachineByName(machineName);
			if (existing != null) {
				validateExistingMachine(existing, machineName);
				return;
			}
			logger.info("Machine {} is not on the server yet; adding it", machineName);
		}

		login(loginPage);

		if (!loginPage.isMachineNotFoundMessageDisplayed(ArcConfigManager.getWaitSeconds("machineNotFoundWaitSeconds"))) {
			if (machineName == null) {
				machineAlreadyAdded = true;
				throw new SkipException("Device is already onboarded; machine details could not be read to validate it");
			}
			fail("Machine " + machineName
					+ " is not on the server, but the app did not show the 'device has not been onboarded' message");
		}

		if (machineName == null) {
			loginPage.clickandHold();
			assertTrue(loginPage.isCopyTextPopupDisplayed(), "verify if copy text popup displayed");
			loginPage.clickOnCopyTextButton();
			loginPage.getMachineDetails();
		}
		String id = AdminTestUtil.createOrFindMachine(BasePage.getSignPublicKey(), BasePage.getPublicKey(),
				BasePage.getName());
		assertEquals(AdminTestUtil.activateMachine(id), MACHINE_ACTIVATED, "verify if machine is activated");
	}

	@Test(priority = 1, description = "Verify initial app launch after machine details are configured")
	public void initialLaunch() throws InterruptedException {
		if (machineSetupFailed) {
			throw new SkipException("addMachineDetails failed, so the initial login cannot succeed");
		}
		if (machineOnOtherCenter != null) {
			throw new SkipException("Machine is on center " + machineOnOtherCenter + " after an earlier CenterRemap run, "
					+ "so the initial login is skipped. CenterRemap moves it back to regCenterId first; for other "
					+ "suites, run CenterRemap or clear the app data.");
		}
		LoginPageEnglish loginPage = new LoginPageEnglish(driver);

		boolean partlySynced = loginPage.isLanguageSelectionDisplayed(ArcConfigManager.getWaitSeconds("languageCheckWaitSeconds"));
		if (partlySynced) {
			logger.info("Other languages are listed, so a sync ran before; logging in to complete it");
		}

		if (!machineAlreadyAdded && !partlySynced) {
			logger.info("Waiting {} min for the new machine to become available", ArcConfigManager.getWait("firstLoginDelaySeconds").toMinutes());
			Thread.sleep(ArcConfigManager.getWait("firstLoginDelaySeconds").toMillis());
		}
		long deadline = System.currentTimeMillis() + ArcConfigManager.getWait("initialSyncTimeoutSeconds").toMillis();
		boolean syncRan = partlySynced;

		for (int attempt = 1;; attempt++) {
			if (attempt > 1) {
				loginPage.relaunchApplication();
			}
			logger.info("Initial login attempt {}", attempt);
			login(loginPage);

			int waitSeconds = syncResultWaitSeconds(deadline);
			InitialSyncResult result = syncRan
					? loginPage.waitForInitialSyncResult(waitSeconds, 0)
					: loginPage.waitForInitialSyncResult(waitSeconds);
			if (result != InitialSyncResult.NO_RESULT) {
				syncRan = true;
			}
			if (result == InitialSyncResult.COMPLETED) {
				logger.info("Initial sync completed on attempt {}", attempt);
				return;
			}
			if (result == InitialSyncResult.FAILED && synchronizeAfterFailedInitialSync(loginPage, deadline)) {
				logger.info("Manual sync completed after failed initial sync (attempt {})", attempt);
				return;
			}
			// Typical after an earlier failed auto-sync: the next login goes straight in and no initial sync runs
			if (result == InitialSyncResult.LOGGED_IN_WITHOUT_SYNC && synchronizeFromHome(loginPage, deadline)) {
				logger.info("Manual sync completed after login without initial sync (attempt {})", attempt);
				return;
			}
			if (result == InitialSyncResult.APP_CLOSED && relaunchAndSynchronize(loginPage, deadline)) {
				logger.info("Manual sync completed after the app closed during the initial sync (attempt {})", attempt);
				return;
			}

			long remaining = deadline - System.currentTimeMillis();
			if (remaining <= 0) {
				fail("Initial sync did not complete within " + ArcConfigManager.getWait("initialSyncTimeoutSeconds").toMinutes() + " minutes ("
						+ attempt + " login attempts)");
			}
			if (result == InitialSyncResult.LOGIN_STUCK) {
				logger.info("Login did not go through; relaunching and logging in again");
				continue;
			}
			if (syncRan) {
				// The machine is known to the server; nothing to wait for, so retry the manual sync now
				logger.info("Manual sync did not complete; relaunching and retrying now");
				continue;
			}
			long sleep = Math.min(ArcConfigManager.getWait("loginRetryIntervalSeconds").toMillis(), remaining);
			logger.info("Sync gave no result; retrying login in {} s", sleep / 1000);
			Thread.sleep(sleep);
		}
	}

	/** Copies the device credentials from the MOSIP logo popup; returns the machine name, or null if it does not open. */
	private String copyMachineDetailsFromDevice(LoginPageEnglish loginPage) {
		try {
			loginPage.clickandHold();
		} catch (TimeoutException e) {
			logger.info("MOSIP logo not found before login; using the login-first flow");
			return null;
		}
		if (!loginPage.isCopyTextPopupDisplayed(ArcConfigManager.getWaitSeconds("copyTextPopupWaitSeconds"))) {
			logger.info("Device Credentials popup did not open before login; using the login-first flow");
			return null;
		}
		loginPage.clickOnCopyTextButton();
		loginPage.getMachineDetails();
		loginPage.closeDeviceCredentialsPopup();
		return BasePage.getName();
	}

	/** Checks the machine on the server matches this device, and activates it if needed. */
	private void validateExistingMachine(JSONObject existing, String machineName) {
		String id = existing.optString("id");
		assertEquals(existing.optString("name"), machineName,
				"verify the machine on the server matches this device's machine name");
		AdminTestUtil.requireSameKeys(existing, BasePage.getSignPublicKey(), BasePage.getPublicKey());
		if (!existing.optBoolean("isActive", false)) {
			logger.info("Machine {} (id {}) is inactive; activating it", machineName, id);
			assertEquals(AdminTestUtil.activateMachine(id), MACHINE_ACTIVATED, "verify if machine is activated");
		}
		machineAlreadyAdded = true;
		logger.info("Machine already added: {} (id {})", machineName, id);

		String center = existing.optString("regCenterId");
		String expectedCenter = BaseTestCase.propsKernel.getProperty("regCenterId");
		if (!center.isEmpty() && expectedCenter != null && !expectedCenter.equals(center)) {
			machineOnOtherCenter = center;
			logger.warn("Machine {} is on center {}, not regCenterId {} (left there by an earlier CenterRemap run)",
					machineName, center, expectedCenter);
		}
	}

	private void login(LoginPageEnglish loginPage) {
		loginPage.enterUserName(KeycloakUserManager.moduleSpecificUser);
		assertTrue(loginPage.isNextButtonEnabled(), "verify if the next button enabled");
		loginPage.clickOnNextButton();

		assertTrue(loginPage.isBackButtonDisplayed(), "Verify if back button is displayed");
		assertTrue(loginPage.isForgetOptionDisplayed(), "Verify if forget password option is displayed");
		assertTrue(loginPage.isPasswordHeaderDisplayed(), "Verify if the password input box header displayed");
		loginPage.enterPassword(ArcConfigManager.getIAMUsersPassword());

		assertTrue(loginPage.isLoginButtonEnabled(), "Verify if the login button enabled");
		loginPage.clickOnloginButton();
	}

	private boolean synchronizeAfterFailedInitialSync(LoginPageEnglish loginPage, long deadline) {
		if (System.currentTimeMillis() >= deadline) {
			return false;
		}
		try {
			logger.info("Initial sync failed; relaunching and logging in again to run Synchronize Data");
			loginPage.relaunchApplication();
			login(loginPage);
		} catch (RuntimeException | AssertionError e) {
			logger.warn("Login after failed initial sync did not work: {}", e.getMessage());
			return false;
		}
		return synchronizeFromHome(loginPage, deadline);
	}

	/** The configured wait, cut short so that it never runs past the initial sync deadline. */
	private static Duration cappedByDeadline(String waitKey, long deadline) {
		Duration configured = ArcConfigManager.getWait(waitKey);
		Duration remaining = Duration.ofMillis(Math.max(0, deadline - System.currentTimeMillis()));
		return remaining.compareTo(configured) < 0 ? remaining : configured;
	}

	private static int syncResultWaitSeconds(long deadline) {
		return (int) cappedByDeadline("syncResultWaitSeconds", deadline).getSeconds();
	}

	/** Relaunches the app, logs in, and runs Synchronize Data if the login lands on the home page. */
	private boolean relaunchAndSynchronize(LoginPageEnglish loginPage, long deadline) {
		if (System.currentTimeMillis() >= deadline) {
			return false;
		}
		try {
			logger.info("Relaunching the Registration Client after it closed during the initial sync");
			loginPage.relaunchApplication();
			login(loginPage);
		} catch (RuntimeException | AssertionError e) {
			logger.warn("Login after the app closed did not work: {}", e.getMessage());
			return false;
		}
		// A sync already ran (and crashed), so the app will not start one: go straight to Synchronize Data
		InitialSyncResult result = loginPage.waitForInitialSyncResult(syncResultWaitSeconds(deadline), 0);
		switch (result) {
		case COMPLETED:
			return true;
		case LOGGED_IN_WITHOUT_SYNC:
			return synchronizeFromHome(loginPage, deadline);
		case FAILED:
			return synchronizeAfterFailedInitialSync(loginPage, deadline);
		default:
			logger.info("No usable result after relaunch: {}", result);
			return false;
		}
	}

	private boolean synchronizeFromHome(LoginPageEnglish loginPage, long deadline) {
		if (System.currentTimeMillis() >= deadline) {
			return false;
		}
		try {
			if (!loginPage.isHomePageDisplayed(2) && loginPage.isSkipToHomeButtonDisplayed(ArcConfigManager.getWaitSeconds("skipToHomeWaitSeconds"))) {
				loginPage.clickOnSkipToHomeButton();
			}
			RegistrationTasksPageEnglish homePage = new RegistrationTasksPageEnglish(driver);
			homePage.handleLocationPermission();
			homePage.startManualSync();
			return homePage.waitForManualSyncResult(cappedByDeadline("manualSyncTimeoutSeconds", deadline));
		} catch (RuntimeException e) {
			logger.warn("Manual sync from the home page did not work: {}", e.getMessage());
			return false;
		}
	}

}
