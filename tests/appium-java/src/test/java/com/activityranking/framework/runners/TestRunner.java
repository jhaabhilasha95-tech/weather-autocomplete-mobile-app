package com.activityranking.framework.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * TestRunner – TestNG entry point for the Cucumber test suite.
 *
 * Extends AbstractTestNGCucumberTests which wires Cucumber scenarios
 * into TestNG's @Test lifecycle via a @DataProvider.
 *
 * ── Run commands ──────────────────────────────────────────────
 *
 * Run all tests:
 *   mvn test -DplatformName=android
 *   mvn test -DplatformName=ios
 *
 * Run by TC tag (single manual test case):
 *   mvn test -DplatformName=android -Dcucumber.filter.tags="@TC-01"
 *
 * Run a section:
 *   mvn test -DplatformName=android -Dcucumber.filter.tags="@autocomplete"
 *
 * Run Android-only scenarios:
 *   mvn test -DplatformName=android -Dcucumber.filter.tags="@android"
 *
 * Run iOS-only scenarios:
 *   mvn test -DplatformName=ios -Dcucumber.filter.tags="@ios"
 *
 * Run edge cases only:
 *   mvn test -DplatformName=android -Dcucumber.filter.tags="@edge"
 *
 * Run negative scenarios only:
 *   mvn test -DplatformName=android -Dcucumber.filter.tags="@negative"
 *
 * ── Parallel execution ────────────────────────────────────────
 * Set parallel = true in @DataProvider below, and configure
 * thread-count in testng.xml to run scenarios concurrently.
 * Each scenario gets its own driver instance via TestContext + Hooks.
 */
@CucumberOptions(

        // Path to the .feature files
        features = "src/test/resources/features",

        // Packages containing step definitions and hooks
        glue = {
                "com.activityranking.framework.stepdefs",
                "com.activityranking.framework.hooks"
        },

        // Report plugins
        plugin = {
                "pretty",                                            // console output
                "html:target/cucumber-reports/report.html",         // HTML report
                "json:target/cucumber-reports/report.json",         // JSON for CI / Allure
                "testng:target/cucumber-reports/testng-report.xml"  // TestNG XML report
        },

        monochrome = true
)
public class TestRunner extends AbstractTestNGCucumberTests {

    /**
     * Overriding scenarios() enables parallel scenario execution.
     *
     * parallel = false  → scenarios run sequentially (default, safe for single device)
     * parallel = true   → scenarios run concurrently (use with device farm / emulator pool)
     *
     * Thread count is controlled by testng.xml <suite thread-count="N">
     */
    @Override
    @DataProvider(parallel = false)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
