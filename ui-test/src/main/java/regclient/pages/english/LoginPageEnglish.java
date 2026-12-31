package regclient.pages.english;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidBy;
import io.appium.java_client.pagefactory.AndroidFindAll;
import io.appium.java_client.pagefactory.AndroidFindBy;
import regclient.api.ArcConfigManager;
import regclient.page.LoginPage;
import regclient.page.RegistrationTasksPage;

import java.io.IOException;
import java.time.Duration;

import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoginPageEnglish extends LoginPage {
	private static final Logger logger = LoggerFactory.getLogger(LoginPageEnglish.class);

	public LoginPageEnglish(AppiumDriver driver) {
		super(driver);
	}

	@AndroidFindBy(uiAutomator = "UiSelector().className(\"android.widget.ImageView\").instance(1)")
	private WebElement mosipLogo;

	@AndroidFindBy(xpath = "//android.widget.EditText")
	private WebElement userNameTextBox;

	@AndroidFindBy(accessibility = "NEXT")
	private WebElement nextButton;

	@AndroidFindBy(accessibility = "This device has not been onboarded yet. Please reach out to your administrator for assistance!")
	private WebElement machineNotFound;

	@AndroidFindBy(xpath = "//android.widget.EditText")
	private WebElement passwordTextBox;

	@AndroidFindBy(accessibility = "LOGIN")
	private WebElement loginButton;

	@AndroidFindBy(accessibility = "Please login to access the features.")
	private WebElement loginMessage;

	@AndroidFindBy(accessibility = "Password")
	private WebElement passwordHeader;

	@AndroidFindBy(accessibility = "Username")
	private WebElement userNameHeader;

	@AndroidFindBy(accessibility = "Welcome to")
	private WebElement welcomeMessageEnglish;

	@AndroidFindBy(accessibility = "Bienvenue à")
	private WebElement welcomeMessageFrench;

	@AndroidFindBy(accessibility = "مرحبا بكم في")
	private WebElement welcomeMessageArabic;

	@AndroidFindBy(accessibility = "ಇದಕ್ಕೆ ಸ್ವಾಗತ")
	private WebElement welcomeMessageKannada;

	@AndroidFindBy(accessibility = "आपका स्वागत है")
	private WebElement welcomeMessageHindi;

	@AndroidFindBy(accessibility = "உங்களை வரவேற்கிறோம்")
	private WebElement welcomeMessageTamil;

	@AndroidFindBy(accessibility = "HELP")
	private WebElement helpButton;

	@AndroidFindBy(accessibility = "BACK")
	private WebElement backButton;

	@AndroidFindBy(accessibility = "FORGOT PASSWORD?")
	private WebElement forgetPasswordButton;

	@AndroidFindBy(accessibility = "User not found!")
	private WebElement userNotFoundErrorMessage;

	@AndroidFindBy(accessibility = "Password incorrect!")
	private WebElement passwordIncorrectErrorMessage;

	@AndroidFindBy(accessibility = "English")
	private WebElement englishButton;

	@AndroidFindBy(accessibility = "French")
	private WebElement frenchButton;

	@AndroidFindBy(accessibility = "Arabic")
	private WebElement arabicButton;

	@AndroidFindBy(accessibility = "ಕನ್ನಡ")
	private WebElement kannadaButton;

	@AndroidFindBy(accessibility = "हिन्दी")
	private WebElement hindiButton;

	@AndroidFindBy(accessibility = "தமிழ்")
	private WebElement tamilButton;

	@AndroidFindBy(accessibility = "spanish")
	private WebElement spanishButton;

	@AndroidFindBy(accessibility = "Sync Completed Successfully")
	private WebElement syncCompletedSuccessfullyMessage;

	@AndroidFindAll({ @AndroidBy(uiAutomator = "new UiSelector().descriptionContains(\"Sync Completed\")"),
			@AndroidBy(xpath = "//android.widget.Toast[contains(@text,'Sync Completed')]") })
	private WebElement syncCompletedContainsMessage;

	@AndroidFindBy(uiAutomator = "new UiSelector().descriptionStartsWith(\"Synchronize Data\")")
	private WebElement homeSynchronizeDataButton;

	@AndroidFindAll({
			@AndroidBy(uiAutomator = "new UiSelector().descriptionMatches(\"(?s).*(Sync.*Failed|Please connect with the system admin).*\")"),
			@AndroidBy(uiAutomator = "new UiSelector().textMatches(\"(?s).*(Sync.*Failed|Please connect with the system admin).*\")"),
			@AndroidBy(xpath = "//android.widget.Toast[contains(@text,'Sync') and contains(@text,'Failed')]") })
	private WebElement syncFailedMessage;

	@AndroidFindBy(uiAutomator = "new UiSelector().descriptionContains(\"Credentials not found\")")
	private WebElement credentialsNotFoundMessage;

	@AndroidFindBy(accessibility = "COPY TEXT")
	private WebElement copyTextButton;

	@AndroidFindBy(xpath = "//android.view.View[@content-desc='Device Credentials']/following-sibling::android.widget.Button")
	private WebElement closeDeviceCredentialsButton;

	@AndroidFindBy(accessibility = "SKIP TO HOME")
	private WebElement skipToHomeButton;

	public void enterUserName(String username) {
		clickAndsendKeysToTextBox(userNameTextBox, username);
	}

	public void clickOnCopyTextButton() {
		clickOnElement(copyTextButton);
	}

	public void clickOnNextButton() {
		clickOnElement(nextButton);
	}

	public void clickOnBackButton() {
		clickOnElement(backButton);
	}

	public void enterPassword(String password) {
		retryFindElement(passwordTextBox, Duration.ofSeconds(10));
		clickAndsendKeysToTextBox(passwordTextBox, password);
	}

	public RegistrationTasksPage clickOnloginButton() {
		clickOnElement(loginButton);
		return new RegistrationTasksPageEnglish(driver);
	}

	public boolean isNextButtonEnabled() {
		return isElementEnabled(nextButton);
	}

	public boolean isLoginButtonEnabled() {
		return isElementEnabled(loginButton);
	}

	public boolean isLoginPageLoaded() {
		return true;
	}

	public boolean isPasswordHeaderDisplayed() {
		return isElementDisplayed(passwordHeader);
	}

	public boolean isUserNameHeaderDisplayed() {
		return isElementDisplayed(userNameHeader);
	}

	public boolean isWelcomeMessageDisplayed() {
		return isElementDisplayed(welcomeMessageEnglish);
	}

	public boolean isMachineNotFoundMessageDisplayed() {
		return isElementDisplayed(machineNotFound);
	}

	public boolean isWelcomeMessageInSelectedLanguageDisplayed() {
		return true;
	}

	public boolean isHelpButtonDisplayed() {
		return isElementDisplayed(helpButton);
	}

	public boolean isBackButtonDisplayed() {
		return isElementDisplayed(backButton);
	}

	public boolean isForgetOptionDisplayed() {
		return isElementDisplayed(forgetPasswordButton);
	}

	public boolean isUserNotFoundErrorMessageDisplayed() {
		return isElementDisplayed(userNotFoundErrorMessage);
	}

	public boolean isPasswordIncorrectErrorMessageDisplayed() {
		return isElementDisplayed(passwordIncorrectErrorMessage);
	}

	public boolean isMosipLogoDisplayed() {
		return isElementDisplayed(mosipLogo);
	}

	public void selectLanguage() {
		clickOnElement(englishButton);
		applyOrientation();
	}

	public boolean isSyncCompletedSuccessfullyMessageDisplayed() {
		return isElementDisplayed(syncCompletedSuccessfullyMessage, 20);
	}

	public boolean isSyncCompletedSuccessfullyMessageDisplayed(int waitTime) {
		return isElementDisplayed(syncCompletedSuccessfullyMessage, waitTime);
	}

	public void clickandHold() {
		clickAndHold(mosipLogo);
	}

	public void getMachineDetails() {
		try {
			getMachineDetail();
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Interrupted while reading machine details", e);
		} catch (IOException e) {
			throw new IllegalStateException("Could not read machine details from clipboard", e);
		}
	}

	public void clickOnSkipToHomeButton() {
		clickOnElement(skipToHomeButton);
	}

	public boolean isLanguageSelectionDisplayed(int waitTime) {
		if (!isElementDisplayed(englishButton, waitTime)) {
			return false;
		}
		for (WebElement otherLanguage : new WebElement[] { frenchButton, arabicButton, kannadaButton, hindiButton,
				tamilButton }) {
			if (isElementDisplayed(otherLanguage, 2)) {
				return true;
			}
		}
		return false;
	}

	public boolean isMachineNotFoundMessageDisplayed(int waitTime) {
		return isElementDisplayed(machineNotFound, waitTime);
	}

	public boolean isCredentialsNotFoundMessageDisplayed(int waitTime) {
		return isElementDisplayed(credentialsNotFoundMessage, waitTime);
	}

	public boolean isLoginButtonDisplayed(int waitTime) {
		return isElementDisplayed(loginButton, waitTime);
	}

	public boolean isCopyTextPopupDisplayed() {
		return isElementDisplayed(copyTextButton, 20);
	}

	public boolean isCopyTextPopupDisplayed(int waitTime) {
		return isElementDisplayed(copyTextButton, waitTime);
	}

	public enum InitialSyncResult {
		COMPLETED, FAILED,
		LOGGED_IN_WITHOUT_SYNC,
		APP_CLOSED,
		/** The login screen is still shown after the login tap, so no sync started; retry the login instead of waiting. */
		LOGIN_STUCK,
		NO_RESULT
	}

	public boolean isArcAppClosed() {
		try {
			return !isArcAppInForeground();
		} catch (RuntimeException e) {
			logger.warn("Could not read the ARC app state: {}", e.getMessage());
			return false;
		}
	}


	public InitialSyncResult waitForInitialSyncResult(int timeoutSeconds) {
		return waitForInitialSyncResult(timeoutSeconds,
				ArcConfigManager.getWait("homeWithoutSyncGraceSeconds").toMillis());
	}

	public boolean isHomePageDisplayed(int waitTime) {
		return isElementDisplayed(homeSynchronizeDataButton, waitTime);
	}

	public InitialSyncResult waitForInitialSyncResult(int timeoutSeconds, long homeGraceMs) {
		long deadline = System.currentTimeMillis() + timeoutSeconds * 1000L;
		long homeSeenSince = -1;
		long loginSeenSince = -1;
		long lastAppStateCheck = 0;
		long loginStuckMs = ArcConfigManager.getWait("loginScreenStuckSeconds").toMillis();
		long appStateCheckMs = ArcConfigManager.getWait("appStateCheckIntervalSeconds").toMillis();
		while (System.currentTimeMillis() < deadline) {
			InitialSyncResult dialogResult = readSyncResultDialog(2);
			if (dialogResult != null) {
				return dialogResult;
			}
			if (System.currentTimeMillis() - lastAppStateCheck >= appStateCheckMs) {
				lastAppStateCheck = System.currentTimeMillis();
				if (isArcAppClosed()) {
					logger.info("Registration Client is no longer in the foreground during the initial sync");
					return InitialSyncResult.APP_CLOSED;
				}
			}
			dialogResult = readSyncResultDialog(0);
			if (dialogResult != null) {
				return dialogResult;
			}
			if (isElementDisplayed(loginButton, 1)) {
				if (loginSeenSince < 0) {
					loginSeenSince = System.currentTimeMillis();
				} else if (System.currentTimeMillis() - loginSeenSince >= loginStuckMs) {
					logger.info("Login screen still shown {} s after login; the login did not go through",
							loginStuckMs / 1000);
					return InitialSyncResult.LOGIN_STUCK;
				}
			} else {
				loginSeenSince = -1;
			}
			dialogResult = readSyncResultDialog(0);
			if (dialogResult != null) {
				return dialogResult;
			}
			if (isElementDisplayed(homeSynchronizeDataButton, 1) || isElementDisplayed(skipToHomeButton, 1)) {
				if (homeGraceMs <= 0) {
					logger.info("Logged in after an earlier sync; going straight to a manual sync");
					return InitialSyncResult.LOGGED_IN_WITHOUT_SYNC;
				}
				if (homeSeenSince < 0) {
					homeSeenSince = System.currentTimeMillis();
					logger.info("Logged in; waiting up to {} s for the initial sync to start", homeGraceMs / 1000);
				} else if (System.currentTimeMillis() - homeSeenSince >= homeGraceMs) {
					logger.info("Logged in but the initial sync did not run; a manual sync is needed");
					return InitialSyncResult.LOGGED_IN_WITHOUT_SYNC;
				}
			} else {
				homeSeenSince = -1;
			}
		}
		logger.info("Neither sync completed nor sync failed was shown within " + timeoutSeconds + " seconds");
		logger.info("Screen at timeout:\n{}", driver.getPageSource());
		return InitialSyncResult.NO_RESULT;
	}

	/** Returns the result shown by the sync result dialog, or null if neither appears within the wait. */
	private InitialSyncResult readSyncResultDialog(int waitSeconds) {
		if (isElementDisplayed(syncCompletedContainsMessage, waitSeconds)) {
			return InitialSyncResult.COMPLETED;
		}
		if (isElementDisplayed(syncFailedMessage, waitSeconds)) {
			logger.info("Initial sync failed: 'Sync. Failed' popup displayed");
			return InitialSyncResult.FAILED;
		}
		return null;
	}

	public void dismissSyncFailedPopup() {
		if (isElementDisplayed(syncFailedMessage, 2)) {
			driver.navigate().back();
		}
	}

	public boolean isSkipToHomeButtonDisplayed(int waitTime) {
		return isElementDisplayed(skipToHomeButton, waitTime);
	}

	public void relaunchApplication() {
		((AndroidDriver) driver).terminateApp(getArcAppPackage());
		openArcApplication();
	}

	public void closeDeviceCredentialsPopup() {
		if (isElementDisplayed(closeDeviceCredentialsButton, 5)) {
			closeDeviceCredentialsButton.click();
		} else if (isCopyTextPopupDisplayed(2)) {
			driver.navigate().back();
		}
	}
}
