package com.activityranking.framework.driver;

import io.appium.java_client.AppiumDriver;

/**
 * ════════════════════════════════════════════════════════════════
 * DriverManager  –  Singleton-per-Scenario Driver Lifecycle
 * ════════════════════════════════════════════════════════════════
 *
 * WHAT THIS SOLVES
 * ─────────────────
 * Cucumber + PicoContainer creates every step-definition class
 * BEFORE the @Before hook runs.  If page objects or WaitUtils are
 * initialised in a step-def constructor they receive a null driver.
 *
 * DriverManager uses a ThreadLocal so the driver is:
 *   • Created once per scenario  (in Hooks @Before)
 *   • Available to ANY class in the same thread via getDriver()
 *   • Invisible to other threads (safe for parallel execution)
 *   • Released cleanly after the scenario (in Hooks @After)
 *
 * THREAD MODEL
 * ─────────────
 * Sequential run (default):  one thread → one driver in ThreadLocal
 * Parallel run  (TestNG DP): each thread gets its own slot in the
 *   ThreadLocal; scenarios never share a driver instance.
 *
 * USAGE
 * ──────
 *   // Hooks @Before:
 *   DriverManager.setDriver(DriverConfig.createDriver());
 *
 *   // Anywhere (pages, steps, context):
 *   AppiumDriver driver = DriverManager.getDriver();
 *
 *   // Hooks @After:
 *   DriverManager.getDriver().quit();
 *   DriverManager.removeDriver();
 * ════════════════════════════════════════════════════════════════
 */
public final class DriverManager {

    /**
     * One AppiumDriver slot per thread.
     * InheritableThreadLocal is used so that child threads spawned by
     * the scenario thread (e.g., async callbacks) can still read the driver.
     */
    private static final InheritableThreadLocal<AppiumDriver> DRIVER =
            new InheritableThreadLocal<>();

    // Utility class – no instantiation
    private DriverManager() {}

    // ── Write ─────────────────────────────────────────────────────

    /**
     * Stores the given driver in the current thread's slot.
     * Called exclusively from {@code Hooks#setUp()}.
     *
     * @param driver freshly created AppiumDriver session
     * @throws IllegalArgumentException if driver is null
     */
    public static void setDriver(AppiumDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("Cannot register a null AppiumDriver");
        }
        DRIVER.set(driver);
    }

    // ── Read ──────────────────────────────────────────────────────

    /**
     * Returns the AppiumDriver for the current thread (current scenario).
     *
     * @return the AppiumDriver instance
     * @throws IllegalStateException if called before {@code setDriver()} – i.e.,
     *         outside a scenario (e.g., in a step-def constructor)
     */
    public static AppiumDriver getDriver() {
        AppiumDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "No AppiumDriver in current thread. " +
                    "DriverManager.getDriver() must only be called inside a scenario " +
                    "(after @Before has run). Never call it in a step-def constructor.");
        }
        return driver;
    }

    // ── Cleanup ───────────────────────────────────────────────────

    /**
     * Removes the driver reference from the ThreadLocal after the session
     * has been quit.  Prevents memory leaks in thread-pool environments.
     * Called exclusively from {@code Hooks#tearDown()}.
     */
    public static void removeDriver() {
        DRIVER.remove();
    }

    // ── Guard ─────────────────────────────────────────────────────

    /**
     * Returns {@code true} if a driver has been registered for the current thread.
     * Useful in teardown to avoid double-quit on already-null sessions.
     */
    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }
}
