package regclient.pages.english;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

import org.openqa.selenium.WebElement;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidBy;
import io.appium.java_client.pagefactory.AndroidFindAll;
import io.appium.java_client.pagefactory.AndroidFindBy;
import regclient.api.ArcConfigManager;
import regclient.page.DashboardPage;
import regclient.page.OperationalTaskPage;
import regclient.page.ProfilePage;
import regclient.page.RegistrationTasksPage;
import regclient.page.SelectLanguagePage;

public class RegistrationTasksPageEnglish extends RegistrationTasksPage {
	private static final Logger logger = LoggerFactory.getLogger(RegistrationTasksPageEnglish.class);

	@AndroidFindBy(accessibility = "Registration Tasks")
	private WebElement registrationTasksTitle;

	@AndroidFindBy(uiAutomator = "new UiSelector().descriptionContains(\"Dashboard\")")
	private WebElement dashboardButton;

	@AndroidFindBy(uiAutomator = "new UiSelector().descriptionContains(\"Profile\")")
	private WebElement profileButton;

	@AndroidFindBy(accessibility = "Operational Tasks")
	private WebElement operationalTaskPageTitle;

	@AndroidFindBy(accessibility = "New Registration")
	private WebElement newRegistrationButton;

	@AndroidFindBy(uiAutomator = "new UiSelector().descriptionContains(\"Update\")")
	private WebElement updateUinButton;

	@AndroidFindBy(accessibility = "Lost UIN")
	private WebElement lostUinButton;

	@AndroidFindBy(accessibility = "Biometric correction")
	private WebElement biometricCorrectionButton;

	@AndroidFindBy(xpath = "//android.widget.Toast[@text=\"Policy key Sync Completed\"]")
	private WebElement policykeySyncCompletedMessage;

	@AndroidFindBy(xpath = "//android.widget.Toast[@text=\"Master Data Sync Completed\"]")
	private WebElement masterDataSyncCompletedMessage;

	@AndroidFindBy(xpath = "//android.widget.Toast[@text=\"Script Sync Completed\"]")
	private WebElement scriptSyncCompletedMessage;

	@AndroidFindBy(uiAutomator = "new UiSelector().descriptionStartsWith(\"Synchronize Data\")")
	private WebElement synchronizeDataButton;

	@AndroidFindBy(accessibility = "Settings\nTab 2 of 4")
	private WebElement settingsButton;

	@AndroidFindBy(id = "com.android.permissioncontroller:id/permission_message")
	private WebElement locationPermissionMessage;

	@AndroidFindBy(id = "com.android.permissioncontroller:id/permission_allow_foreground_only_button")
	private WebElement allowWhileUsingButton;

	@AndroidFindBy(id = "com.android.permissioncontroller:id/permission_allow_one_time_button")
	private WebElement allowOnceButton;

	@AndroidFindBy(id = "com.android.permissioncontroller:id/permission_deny_button")
	private WebElement dontAllowButton;
	
	@AndroidFindBy(accessibility = "Sync Completed Successfully")
	private WebElement syncCompletedPopup;
	
	@AndroidFindBy(accessibility = "Restart")
	private WebElement restartButton;

	@AndroidFindAll({
			@AndroidBy(uiAutomator = "new UiSelector().descriptionMatches(\"(?s).*(Sync.*Failed|Please connect with the system admin).*\")"),
			@AndroidBy(uiAutomator = "new UiSelector().textMatches(\"(?s).*(Sync.*Failed|Please connect with the system admin).*\")"),
			@AndroidBy(xpath = "//android.widget.Toast[contains(@text,'Sync') and contains(@text,'Failed')]") })
	private WebElement syncFailedPopup;
	
	@AndroidFindBy(xpath = "//*[contains(@content-desc,'Client Version')]")
	private WebElement clientVersionText;

	/** While a sync runs, the Synchronize Data card shows "Syncing... {progress}%" instead of the last sync time. */
	private static final String SYNC_IN_PROGRESS_TEXT = "Syncing";
	private String syncLabelBeforeClick;

	public RegistrationTasksPageEnglish(AppiumDriver driver) {
		super(driver);
	}

	public SelectLanguagePage clickOnNewRegistrationButton() {
		clickOnElement(newRegistrationButton);
		return new SelectLanguagePageEnglish(driver);
	}

	public void clickOnSynchronizeDataButton() {
		clickOnElement(synchronizeDataButton);
	}

	public boolean isRegistrationTasksPageLoaded() {
		return isElementDisplayed(registrationTasksTitle, 2000);
	}

	public boolean isOperationalTaskDisplayed() {
		return isElementDisplayed(operationalTaskPageTitle);
	}

	public boolean isPolicykeySyncCompletedDisplayed() {
		return isElementDisplayed(policykeySyncCompletedMessage);
	}

	public boolean isMasterDataSyncCompletedDisplayed() {
		return isElementDisplayed(masterDataSyncCompletedMessage);
	}

	public boolean isScriptSyncCompletedDisplayed() {
		return isElementDisplayed(scriptSyncCompletedMessage);
	}

	public DashboardPage clickOnDashboardButton() {
		clickOnElement(dashboardButton);
		return new DashboardPageEnglish(driver);
	}

	public OperationalTaskPage clickOnOperationalTasksTitle() {
		clickOnElement(operationalTaskPageTitle);
		return new OperationalTaskPageEnglish(driver);
	}

	public boolean isProfileTitleDisplayed() {
		return isElementDisplayed(profileButton);
	}

	public ProfilePage clickProfileButton() {
		clickOnElement(profileButton);
		return new ProfilePageEnglish(driver);
	}

	public SelectLanguagePage clickUpdateMyUINButton() {
		clickOnElement(updateUinButton);
		return new SelectLanguagePageEnglish(driver);
	}

	public boolean isUpdateUINTitleDisplayed() {
		return isElementDisplayed(updateUinButton);
	}

	public boolean isLostUINTitleDisplayed() {
		return isElementDisplayed(lostUinButton);
	}

	public boolean isBiometricCorrectionTitleDisplayed() {
		return isElementDisplayed(biometricCorrectionButton);
	}

	public void clickSynchronizeDataButton() {
		clickOnElement(synchronizeDataButton);
		waitTime(50);
	}

	public boolean checkLastSyncDate() {
		String contentDesc = synchronizeDataButton.getAttribute("content-desc");
		if (contentDesc.contains("Synchronize Data\n" + getCurrentDateWord() + ","))
			return true;
		else
			return false;
	}

	public void clickOnLostUinButton() {
		clickOnElement(lostUinButton);
	}

	public void clickOnSettingsButton() {
		clickOnElement(settingsButton);
	}

	public SelectLanguagePage clickOnBiometricCorrectionButton() {
		clickOnElement(biometricCorrectionButton);
		return new SelectLanguagePageEnglish(driver);
	}

	public void handleLocationPermission() {
		try {
			if (isElementDisplayed(locationPermissionMessage)) {
				clickOnElement(allowWhileUsingButton);
			}
		} catch (Exception e) {
			logger.warn("Location permission prompt could not be handled", e);
		}
	}

	public void clickOnRegistrationTasksTab() {
		clickOnElement(registrationTasksTitle);
	}

	public boolean isSettingsButtonDisplayed() {
		return isElementDisplayed(settingsButton);
	}

	public void startManualSync() {
		syncLabelBeforeClick = readSyncButtonLabel();
		logger.info("Clicking Synchronize Data; button before the click: '{}'", oneLine(syncLabelBeforeClick));
		clickOnElement(synchronizeDataButton);
		waitTime(2);
		logger.info("Screen right after clicking Synchronize Data:");
		logScreen();
	}

	public boolean waitForManualSyncResult(Duration maxWait) {
		long start = System.currentTimeMillis();
		long deadline = start + maxWait.toMillis();
		boolean clickedAgain = false;
		Duration reclickAfter = ArcConfigManager.getWait("noSyncStartedReclickSeconds");
		while (System.currentTimeMillis() < deadline) {
			if (isElementDisplayed(syncCompletedPopup, 3)) {
				clickOnElement(restartButton);
				return true;
			}
			if (isElementDisplayed(syncFailedPopup, 2)) {
				logger.info("Manual sync failed: 'Sync. Failed' popup displayed");
				logScreen();
				return false;
			}
			if (isArcAppClosedSafely()) {
				logger.info("Registration Client is no longer in the foreground during the manual sync");
				logScreen();
				return false;
			}
			if (syncLabelBeforeClick == null || syncLabelBeforeClick.isEmpty()) {
				continue;
			}
			String label = readSyncButtonLabel();
			// The progress text also changes the label, so only a new last sync time counts as finished
			if (!label.isEmpty() && !label.contains(SYNC_IN_PROGRESS_TEXT) && !label.equals(syncLabelBeforeClick)) {
				logger.info("Manual sync finished without a popup: last sync time changed from '{}' to '{}'",
						oneLine(syncLabelBeforeClick), oneLine(label));
				if (isElementDisplayed(syncCompletedPopup, 10)) {
					clickOnElement(restartButton);
				}
				return true;
			}
			// Click again only if the label never changed, i.e. no sync started; never while progress is shown
			if (!clickedAgain && label.equals(syncLabelBeforeClick)
					&& System.currentTimeMillis() - start > reclickAfter.toMillis()) {
				clickedAgain = true;
				logger.info("No sync result {} s after clicking Synchronize Data and the last sync time is unchanged;"
						+ " clicking it again", reclickAfter.getSeconds());
				logScreen();
				clickOnElement(synchronizeDataButton);
			}
		}
		logger.info("Manual sync gave no result within {} s (last sync time before the click: '{}', now: '{}')",
				maxWait.getSeconds(), oneLine(syncLabelBeforeClick), oneLine(readSyncButtonLabel()));
		logScreen();
		return false;
	}

	private String readSyncButtonLabel() {
		return safeGetAttr(synchronizeDataButton, "content-desc");
	}

	private static String oneLine(String text) {
		return text == null ? "" : text.replace('\n', ' ');
	}

	private boolean isArcAppClosedSafely() {
		try {
			return !isArcAppInForeground();
		} catch (RuntimeException e) {
			logger.warn("Could not read the ARC app state: {}", e.getMessage());
			return false;
		}
	}

	private void logScreen() {
		try {
			logger.info("Screen:\n{}", driver.getPageSource());
		} catch (RuntimeException e) {
			logger.warn("Could not read the page source: {}", e.getMessage());
		}
	}

	public void handleIfSyncPopUpDisplayed() {
		waitForSyncPopupAndRestart(syncCompletedPopup, restartButton, Duration.ofMinutes(10));
	}
	
	public boolean isClientVersionDisplayed() {
	    String versionText = clientVersionText.getAttribute("contentDescription");
	    return versionText.contains("Client Version");
	}

}
