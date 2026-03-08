package com.activityranking.framework.hooks;

import com.activityranking.framework.config.DriverConfig;
import com.activityranking.framework.context.TestContext;
import com.activityranking.framework.driver.DriverManager;
import io.appium.java_client.AppiumDriver;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

/**
 * Hooks – Scenario Lifecycle  (the only place the driver is created/destroyed)
 *
 * LIFECYCLE ORDER (per scenario)
 * ───────────────────────────────
 *   1. PicoContainer builds the object graph:
 *        TestContext  ←  Hooks (context)
 *        TestContext  ←  AutocompleteSteps (context)   ← no driver yet
 *        TestContext  ←  SelectionSteps    (context)   ← no driver yet
 *        ...
 *   2. @Before (order=1) runs → DriverManager.setDriver() → context.setDriver()
 *        NOW the driver is available to any class via DriverManager.getDriver()
 *   3. Gherkin steps execute → step defs call context.getSearchPage() etc.
 *        Page objects are created lazily HERE, with a live driver.
 *   4. @After (order=1) runs → screenshot on fail → driver.quit() → DriverManager.removeDriver()
 */
public class Hooks {

    private final TestContext context;

    /** Cucumber PicoContainer injects the scenario-scoped TestContext. */
    public Hooks(TestContext context) {
        this.context = context;
    }

    // ── @Before  –  create the driver; make it available to everyone ──

    /**
     * Runs before every scenario.
     * order = 1 → guaranteed to run before any step-def @Before hooks.
     */
    @Before(order = 1)
    public void setUp(Scenario scenario) {
        System.out.printf("%n▶ Scenario  : %s%n", scenario.getName());
        System.out.printf("  Tags      : %s%n", scenario.getSourceTagNames());
        System.out.printf("  Platform  : %s%n", System.getProperty("platformName", "android"));

        AppiumDriver driver = DriverConfig.createDriver();

        // context.setDriver() registers the driver in DriverManager (ThreadLocal)
        // and invalidates stale page-object cache — single call covers both
        context.setDriver(driver);

        System.out.printf("  Driver    : ready (session=%s)%n", driver.getSessionId());
    }

    // ── @After  –  screenshot on failure; quit driver; clean ThreadLocal ──

    /**
     * Runs after every scenario.
     * order = 1 → runs AFTER all step-def @After hooks.
     */
    @After(order = 1)
    public void tearDown(Scenario scenario) {
        if (!DriverManager.hasDriver()) {
            System.out.println("⚠ No driver found in tearDown – setUp may have failed");
            return;
        }

        AppiumDriver driver = DriverManager.getDriver();

        try {
            if (scenario.isFailed()) {
                System.out.printf("✗ FAILED    : %s%n", scenario.getName());
                try {
                    byte[] screenshot = ((TakesScreenshot) driver)
                            .getScreenshotAs(OutputType.BYTES);
                    scenario.attach(screenshot, "image/png", "failure-screenshot");
                    System.out.println("  Screenshot attached to report");
                } catch (Exception screenshotEx) {
                    System.out.println("  ⚠ Screenshot capture failed: " + screenshotEx.getMessage());
                }
            } else {
                System.out.printf("✔ PASSED    : %s%n", scenario.getName());
            }

            driver.quit();
            System.out.println("◼ Driver session closed");

        } finally {
            // Always remove from ThreadLocal — prevents leaks in parallel runs
            DriverManager.removeDriver();
        }
    }
}
