package com.activityranking.framework.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.time.Duration;

/**
 * ════════════════════════════════════════════════════════════════
 * ConfigLoader  –  Single source of truth for all test configuration
 * ════════════════════════════════════════════════════════════════
 *
 * PRIORITY ORDER (highest → lowest)
 * ────────────────────────────────────
 *   1. JVM system property  (-DplatformName=ios)
 *   2. config.json value    (src/test/resources/config.json)
 *
 * This means you can commit sensible defaults in config.json and
 * override individual values at CI pipeline level with -D flags,
 * without touching any Java source.
 *
 * USAGE
 * ──────
 *   String server  = ConfigLoader.appiumServer();
 *   String device  = ConfigLoader.android().deviceName;
 *   Duration wait  = ConfigLoader.timeouts().implicitWait;
 *   String platform = ConfigLoader.platform();
 *
 * THREAD SAFETY
 * ──────────────
 * The JSON is parsed once at class-load time and stored in static
 * finals.  All accessors are read-only – safe for parallel use.
 * ════════════════════════════════════════════════════════════════
 */
public final class ConfigLoader {

    private static final String CONFIG_FILE = "config.json";

    // ── Parsed JSON root (loaded once at class-load time) ─────────
    private static final JsonNode ROOT;

    static {
        try (InputStream in = ConfigLoader.class
                .getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {

            if (in == null) {
                throw new IllegalStateException(
                        "config.json not found on classpath. " +
                        "Make sure src/test/resources/config.json exists.");
            }
            ROOT = new ObjectMapper().readTree(in);

        } catch (Exception e) {
            throw new ExceptionInInitializerError(
                    "Failed to parse config.json: " + e.getMessage());
        }
    }

    // Utility class – no instantiation
    private ConfigLoader() {}

    // ════════════════════════════════════════════════════════════
    // TOP-LEVEL VALUES
    // ════════════════════════════════════════════════════════════

    /**
     * Active platform: "android" or "ios".
     * Reads "platformName" from config.json.
     * Override: -DplatformName=ios
     */
    public static String platform() {
        return sysProp("platformName",
                ROOT.path("platformName").asText("android")).toLowerCase();
    }

    /**
     * Appium server URL.
     * Override: -Dappium.server=http://192.168.1.10:4723
     */
    public static String appiumServer() {
        return sysProp("appium.server",
                ROOT.path("appiumServer").asText("http://127.0.0.1:4723"));
    }

    // ════════════════════════════════════════════════════════════
    // TIMEOUTS
    // ════════════════════════════════════════════════════════════

    /** Returns a {@link Timeouts} object with all timeout values. */
    public static Timeouts timeouts() {
        JsonNode t = ROOT.path("timeouts");
        return new Timeouts(
                Duration.ofSeconds(t.path("implicitWaitSeconds").asLong(5)),
                Duration.ofSeconds(t.path("newCommandTimeoutSeconds").asLong(120)),
                Duration.ofSeconds(t.path("explicitShortSeconds").asLong(2)),
                Duration.ofSeconds(t.path("explicitMediumSeconds").asLong(5)),
                Duration.ofSeconds(t.path("explicitLongSeconds").asLong(30))
        );
    }

    // ════════════════════════════════════════════════════════════
    // ANDROID CONFIG
    // ════════════════════════════════════════════════════════════

    /** Returns all Android-specific configuration values. */
    public static AndroidConfig android() {
        JsonNode a = ROOT.path("android");
        return new AndroidConfig(
                sysProp("android.device",  a.path("deviceName").asText("emulator-5554")),
                sysProp("android.version", a.path("platformVersion").asText("14")),
                sysProp("android.app",     a.path("appPath").asText("/path/to/ActivityRanking.apk")),
                a.path("automationName").asText("UiAutomator2"),
                a.path("appPackage").asText("com.activityranking.app"),
                a.path("appActivity").asText("com.activityranking.app.MainActivity"),
                a.path("noReset").asBoolean(false),
                a.path("fullReset").asBoolean(false),
                a.path("skipUnlock").asBoolean(true),
                a.path("unicodeKeyboard").asBoolean(true),
                a.path("resetKeyboard").asBoolean(true)
        );
    }

    // ════════════════════════════════════════════════════════════
    // iOS CONFIG
    // ════════════════════════════════════════════════════════════

    /** Returns all iOS-specific configuration values. */
    public static IOSConfig ios() {
        JsonNode i = ROOT.path("ios");
        return new IOSConfig(
                sysProp("ios.device",  i.path("deviceName").asText("iPhone 15 Pro")),
                sysProp("ios.version", i.path("platformVersion").asText("17.4")),
                sysProp("ios.app",     i.path("appPath").asText("/path/to/ActivityRanking.app")),
                i.path("automationName").asText("XCUITest"),
                i.path("bundleId").asText("com.activityranking.app"),
                i.path("noReset").asBoolean(false),
                i.path("autoAcceptAlerts").asBoolean(true),
                i.path("useNewWDA").asBoolean(false),
                i.path("wdaStartupRetries").asInt(3)
        );
    }

    // ════════════════════════════════════════════════════════════
    // INTERNAL HELPER
    // ════════════════════════════════════════════════════════════

    /**
     * Returns the JVM system property if set, otherwise the fallback.
     * This enforces the priority: CLI flag > config.json.
     */
    private static String sysProp(String key, String fallback) {
        String value = System.getProperty(key);
        return (value != null && !value.isBlank()) ? value : fallback;
    }

    // ════════════════════════════════════════════════════════════
    // VALUE OBJECTS  –  simple, immutable config containers
    // ════════════════════════════════════════════════════════════

    /**
     * All timeout values in one object.
     * Use {@link ConfigLoader#timeouts()} to get an instance.
     */
    public static final class Timeouts {
        public final Duration implicitWait;
        public final Duration newCommandTimeout;
        public final Duration explicitShort;
        public final Duration explicitMedium;
        public final Duration explicitLong;

        Timeouts(Duration implicitWait,
                 Duration newCommandTimeout,
                 Duration explicitShort,
                 Duration explicitMedium,
                 Duration explicitLong) {
            this.implicitWait       = implicitWait;
            this.newCommandTimeout  = newCommandTimeout;
            this.explicitShort      = explicitShort;
            this.explicitMedium     = explicitMedium;
            this.explicitLong       = explicitLong;
        }
    }

    /**
     * Android capability values.
     * Use {@link ConfigLoader#android()} to get an instance.
     */
    public static final class AndroidConfig {
        public final String  deviceName;
        public final String  platformVersion;
        public final String  appPath;
        public final String  automationName;
        public final String  appPackage;
        public final String  appActivity;
        public final boolean noReset;
        public final boolean fullReset;
        public final boolean skipUnlock;
        public final boolean unicodeKeyboard;
        public final boolean resetKeyboard;

        AndroidConfig(String deviceName, String platformVersion, String appPath,
                      String automationName, String appPackage, String appActivity,
                      boolean noReset, boolean fullReset,
                      boolean skipUnlock, boolean unicodeKeyboard, boolean resetKeyboard) {
            this.deviceName      = deviceName;
            this.platformVersion = platformVersion;
            this.appPath         = appPath;
            this.automationName  = automationName;
            this.appPackage      = appPackage;
            this.appActivity     = appActivity;
            this.noReset         = noReset;
            this.fullReset       = fullReset;
            this.skipUnlock      = skipUnlock;
            this.unicodeKeyboard = unicodeKeyboard;
            this.resetKeyboard   = resetKeyboard;
        }
    }

    /**
     * iOS capability values.
     * Use {@link ConfigLoader#ios()} to get an instance.
     */
    public static final class IOSConfig {
        public final String  deviceName;
        public final String  platformVersion;
        public final String  appPath;
        public final String  automationName;
        public final String  bundleId;
        public final boolean noReset;
        public final boolean autoAcceptAlerts;
        public final boolean useNewWDA;
        public final int     wdaStartupRetries;

        IOSConfig(String deviceName, String platformVersion, String appPath,
                  String automationName, String bundleId,
                  boolean noReset, boolean autoAcceptAlerts,
                  boolean useNewWDA, int wdaStartupRetries) {
            this.deviceName        = deviceName;
            this.platformVersion   = platformVersion;
            this.appPath           = appPath;
            this.automationName    = automationName;
            this.bundleId          = bundleId;
            this.noReset           = noReset;
            this.autoAcceptAlerts  = autoAcceptAlerts;
            this.useNewWDA         = useNewWDA;
            this.wdaStartupRetries = wdaStartupRetries;
        }
    }
}
