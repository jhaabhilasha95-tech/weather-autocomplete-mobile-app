package com.activityranking.framework.stepdefs;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;

/**
 * CommonSteps – step definitions for the Background block.
 *
 * The Background runs before every scenario. These steps document
 * preconditions that are fulfilled by the framework itself:
 *   1. The app is already launched by Hooks @Before (DriverConfig.createDriver()).
 *   2. An active internet connection is assumed by default for all tests.
 *   3. The search screen is the home screen of the app.
 *
 * These steps are intentionally lightweight – they log preconditions rather
 * than performing redundant setup that @Before already handles.
 */
public class CommonSteps {

    // ── Background step 1 ─────────────────────────────────────────
    // Fulfilled by Hooks @Before which calls DriverConfig.createDriver()
    @Given("the Activity Ranking app is installed and launched on a mobile device")
    public void appIsInstalledAndLaunched() {
        // Driver creation and app launch are handled by Hooks @Before.
        // This step documents the precondition for readability in the report.
        System.out.println("[Precondition] App launched via Hooks @Before");
    }

    // ── Background step 2 ─────────────────────────────────────────
    @And("the device has an active internet connection")
    public void deviceHasActiveInternet() {
        // Assumed to be true for all non-offline scenarios.
        // Offline scenarios override this condition explicitly in their own @Given.
        System.out.println("[Precondition] Active internet connection assumed");
    }

    // ── Background step 3 ─────────────────────────────────────────
    @And("the user is on the Activity Ranking search screen")
    public void userIsOnSearchScreen() {
        // The search screen is the app's launch screen.
        // Hooks @Before starts a fresh session which lands on the search screen.
        System.out.println("[Precondition] User is on the search screen (app home)");
    }
}
