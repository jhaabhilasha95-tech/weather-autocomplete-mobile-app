package com.activityranking.framework.context;

import com.activityranking.framework.driver.DriverManager;
import com.activityranking.framework.pages.ResultsPage;
import com.activityranking.framework.pages.SearchPage;
import com.activityranking.framework.utils.WaitUtils;
import io.appium.java_client.AppiumDriver;

/**
 * TestContext – Scenario-Scoped Shared State
 *
 * Cucumber PicoContainer creates ONE instance of this class per
 * scenario and injects it into every step-definition class and
 * into Hooks that declare it as a constructor parameter.
 *
 * DRIVER OWNERSHIP
 * ─────────────────
 * TestContext does NOT own the driver.  It delegates all driver
 * access to DriverManager (ThreadLocal). This separates two concerns:
 *   • DriverManager  → WHERE the driver lives (ThreadLocal)
 *   • TestContext    → WHAT TEST STATE flows between step classes
 *
 * PAGE OBJECTS  (lazy initialisation)
 * ─────────────────────────────────────
 * Page objects are created on first access AFTER @Before has run
 * and the driver is available in DriverManager.  They must NEVER
 * be created in a step-def constructor because PicoContainer
 * constructs step defs before @Before executes.
 *
 *   WRONG (bug):
 *     public MySteps(TestContext ctx) {
 *         this.page = ctx.getSearchPage();   // driver is null here!
 *     }
 *
 *   CORRECT (lazy accessor method):
 *     private SearchPage searchPage() { return context.getSearchPage(); }
 *
 * SHARED STATE
 * ─────────────
 * Any value that must flow from one step class to another within
 * the same scenario (e.g., the city name selected in step 1 and
 * asserted in step 5) is stored here.
 */
public class TestContext {

    // ── Page Object cache ─────────────────────────────────────────
    // Null until first access (after driver is available)

    private SearchPage  searchPage;
    private ResultsPage resultsPage;
    private WaitUtils   waitUtils;

    // ── Shared test state ─────────────────────────────────────────

    private String selectedCity;

    // ── Driver  –  delegated entirely to DriverManager ───────────

    /**
     * Returns the AppiumDriver for the current scenario thread.
     * Delegates to DriverManager so the ThreadLocal is the single
     * source of truth.
     *
     * @throws IllegalStateException if called before @Before runs
     */
    public AppiumDriver getDriver() {
        return DriverManager.getDriver();
    }

    /**
     * Registers the driver for the current scenario.
     * Delegates to DriverManager and resets all cached page objects
     * so they are recreated with the new driver session.
     *
     * Called exclusively from {@code Hooks#setUp()}.
     */
    public void setDriver(AppiumDriver driver) {
        DriverManager.setDriver(driver);
        // Clear stale page-object cache from any previous scenario
        invalidatePageObjects();
    }

    // ── Page Objects (lazy init) ─────────────────────────────────

    /**
     * Returns the SearchPage for the current scenario.
     * Created on first call (after @Before); subsequent calls return
     * the cached instance so page state is shared within the scenario.
     */
    public SearchPage getSearchPage() {
        if (searchPage == null) {
            searchPage = new SearchPage(DriverManager.getDriver());
        }
        return searchPage;
    }

    /**
     * Returns the ResultsPage for the current scenario.
     * Created on first call; cached thereafter.
     */
    public ResultsPage getResultsPage() {
        if (resultsPage == null) {
            resultsPage = new ResultsPage(DriverManager.getDriver());
        }
        return resultsPage;
    }

    /**
     * Returns a WaitUtils instance for the current scenario driver.
     * Used by step defs that need raw wait operations not wrapped
     * by a page method (e.g., pausing between background/resume).
     */
    public WaitUtils getWait() {
        if (waitUtils == null) {
            waitUtils = new WaitUtils(DriverManager.getDriver());
        }
        return waitUtils;
    }

    // ── Shared state ─────────────────────────────────────────────

    public String getSelectedCity()            { return selectedCity; }
    public void   setSelectedCity(String city) { this.selectedCity = city; }

    // ── Internal helpers ─────────────────────────────────────────

    /**
     * Clears all cached page objects and WaitUtils.
     * Called by setDriver() so a new scenario always gets fresh instances
     * bound to the new driver session.
     */
    private void invalidatePageObjects() {
        searchPage  = null;
        resultsPage = null;
        waitUtils   = null;
    }
}
