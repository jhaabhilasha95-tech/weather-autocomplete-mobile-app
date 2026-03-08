package com.activityranking.framework.config;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;

import java.net.MalformedURLException;
import java.net.URL;

/**
 * ════════════════════════════════════════════════════════════════
 * DriverConfig  –  Appium driver factory
 * ════════════════════════════════════════════════════════════════
 *
 * All values (device name, app path, timeouts, …) come from
 * ConfigLoader, which reads src/test/resources/config.json.
 *
 * PRIORITY: system property > config.json
 *
 * Run examples:
 *   mvn test                               (uses config.json defaults)
 *   mvn test -DplatformName=ios            (switch platform)
 *   mvn test -Dandroid.device=emulator-5556 (override one device)
 *
 * Only one public member:
 *   createDriver()    – called by Hooks @Before
 * ════════════════════════════════════════════════════════════════
 */
public final class DriverConfig {

    // Utility class – no instantiation
    private DriverConfig() {}

    // ════════════════════════════════════════════════════════════
    // PUBLIC FACTORY
    // ════════════════════════════════════════════════════════════

    /**
     * Creates and returns the AppiumDriver for the configured platform.
     * Platform is read from config.json or overridden with -DplatformName=ios.
     *
     * @return AndroidDriver or IOSDriver depending on platform
     * @throws RuntimeException if the Appium server URL is malformed
     */
    public static AppiumDriver createDriver() {
        String platform = ConfigLoader.platform();
        try {
            if ("ios".equals(platform)) {
                return createIOSDriver();
            } else {
                return createAndroidDriver();
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException(
                    "Malformed Appium server URL: " + ConfigLoader.appiumServer(), e);
        }
    }

    // ════════════════════════════════════════════════════════════
    // ANDROID  (UiAutomator2)
    // ════════════════════════════════════════════════════════════

    private static AndroidDriver createAndroidDriver() throws MalformedURLException {
        ConfigLoader.AndroidConfig cfg      = ConfigLoader.android();
        ConfigLoader.Timeouts      timeouts = ConfigLoader.timeouts();

        UiAutomator2Options options = new UiAutomator2Options();
        options.setPlatformName("Android");
        options.setDeviceName(cfg.deviceName);
        options.setPlatformVersion(cfg.platformVersion);
        options.setApp(cfg.appPath);
        options.setAutomationName(cfg.automationName);
        options.setAppPackage(cfg.appPackage);
        options.setAppActivity(cfg.appActivity);

        options.setNoReset(cfg.noReset);
        options.setFullReset(cfg.fullReset);
        options.setNewCommandTimeout(timeouts.newCommandTimeout);

        options.setSkipUnlock(cfg.skipUnlock);
        options.setUnicodeKeyboard(cfg.unicodeKeyboard);
        options.setResetKeyboard(cfg.resetKeyboard);

        AndroidDriver driver = new AndroidDriver(
                new URL(ConfigLoader.appiumServer()), options);
        driver.manage().timeouts().implicitlyWait(timeouts.implicitWait);
        return driver;
    }

    // ════════════════════════════════════════════════════════════
    // iOS  (XCUITest)
    // ════════════════════════════════════════════════════════════

    private static IOSDriver createIOSDriver() throws MalformedURLException {
        ConfigLoader.IOSConfig ios      = ConfigLoader.ios();
        ConfigLoader.Timeouts  timeouts = ConfigLoader.timeouts();

        XCUITestOptions options = new XCUITestOptions();
        options.setPlatformName("iOS");
        options.setDeviceName(ios.deviceName);
        options.setPlatformVersion(ios.platformVersion);
        options.setApp(ios.appPath);
        options.setAutomationName(ios.automationName);
        options.setBundleId(ios.bundleId);

        options.setNoReset(ios.noReset);
        options.setNewCommandTimeout(timeouts.newCommandTimeout);
        options.setAutoAcceptAlerts(ios.autoAcceptAlerts);
        options.setUseNewWDA(ios.useNewWDA);
        options.setWdaStartupRetries(ios.wdaStartupRetries);

        IOSDriver driver = new IOSDriver(
                new URL(ConfigLoader.appiumServer()), options);
        driver.manage().timeouts().implicitlyWait(timeouts.implicitWait);
        return driver;
    }
}
