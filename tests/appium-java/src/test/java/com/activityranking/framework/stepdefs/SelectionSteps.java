package com.activityranking.framework.stepdefs;

import com.activityranking.framework.context.TestContext;
import com.activityranking.framework.pages.ResultsPage;
import com.activityranking.framework.pages.SearchPage;
import io.cucumber.java.en.*;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * SelectionSteps – step definitions for Section 2 (TC-08 to TC-11).
 *
 * Covers city selection via autocomplete tap and keyboard submit,
 * city header display, and consecutive city replacements.
 *
 * Page objects are accessed via lazy accessor methods (not constructor fields)
 * because PicoContainer builds step-def instances before @Before runs.
 */
public class SelectionSteps {

    private final TestContext context;

    public SelectionSteps(TestContext context) {
        this.context = context;
        // Page objects must NOT be initialised here – driver is null until @Before runs
    }

    private SearchPage  searchPage()  { return context.getSearchPage(); }
    private ResultsPage resultsPage() { return context.getResultsPage(); }

    // ── TC-08 ────────────────────────────────────────────────────
    // Scenario: Tapping an autocomplete suggestion triggers the 7-day ranking

    @When("the user taps {string} from the autocomplete suggestion list")
    public void tapSuggestion(String cityName) {
        context.setSelectedCity(cityName);
        searchPage().selectSuggestion(cityName);
    }

    @Then("a loading indicator should be displayed immediately")
    public void loadingIndicatorShouldAppear() {
        // Assert spinner is visible right after selection (async – check quickly)
        assertThat(resultsPage().isLoadingSpinnerVisible())
                .as("Loading spinner should appear immediately after city selection")
                .isTrue();
    }

    @Then("the {int}-day activity ranking results for {string} should be displayed within {int} seconds")
    public void rankingResultsShouldBeDisplayedWithin(int days, String cityName, int seconds) {
        // Wait up to the given seconds for results to appear
        resultsPage().waitForResultsVisible(Duration.ofSeconds(seconds));

        assertThat(resultsPage().areResultsVisible())
                .as("Activity ranking results for '%s' should be visible within %d seconds",
                        cityName, seconds)
                .isTrue();
    }

    @Then("the loading indicator should disappear once results are shown")
    public void loadingIndicatorShouldDisappear() {
        // Spinner must be gone once results are rendered
        resultsPage().waitForLoadingToComplete();
        assertThat(resultsPage().isLoadingSpinnerVisible())
                .as("Loading spinner should not be visible after results are displayed")
                .isFalse();
    }

    // ── TC-09 ────────────────────────────────────────────────────
    // Scenario: Submitting a city via keyboard search button triggers the ranking

    @When("the user taps the keyboard Search or Submit button")
    public void tapKeyboardSubmit() {
        searchPage().submitSearch();
    }

    @Then("the {int}-day activity ranking results for {string} should be displayed")
    public void rankingResultsShouldBeDisplayed(int days, String cityName) {
        resultsPage().waitForResultsVisible();
        assertThat(resultsPage().areResultsVisible())
                .as("Activity ranking results for '%s' should be visible", cityName)
                .isTrue();
    }

    // ── TC-10 ────────────────────────────────────────────────────
    // Scenario: The selected city name is shown as a header above results

    @When("the user selects {string} from the autocomplete suggestion list")
    public void selectFromSuggestions(String cityName) {
        context.setSelectedCity(cityName);
        searchPage().typeInSearchField(cityName.substring(0, 3)); // type first 3 chars
        searchPage().selectSuggestion(cityName);
    }

    /**
     * Generic city selection without waiting for results.
     * Used in scenarios where loading state must be observed immediately
     * after selection (e.g., TC-EC-05 network switch mid-request).
     */
    @When("the user selects a city from the autocomplete suggestion list")
    public void selectAnyCityFromSuggestions() {
        String cityName = "London";
        context.setSelectedCity(cityName);
        searchPage().typeInSearchField("Lon");
        searchPage().selectSuggestion(cityName);
        // Intentionally no waitForResultsVisible() – caller asserts loading state
    }

    @When("the results are displayed")
    public void waitForResultsDisplayed() {
        resultsPage().waitForResultsVisible();
    }

    @Then("a header or label should show {string} as the selected city")
    public void headerShouldShowCity(String cityName) {
        String headerText = resultsPage().getCityHeaderText();
        assertThat(headerText)
                .as("City header should display '%s'", cityName)
                .containsIgnoringCase(cityName);
    }

    // ── TC-11 ────────────────────────────────────────────────────
    // Scenario: Selecting a new city replaces the previous results entirely

    @When("the user selects {string} and the results are displayed")
    public void selectCityAndWaitForResults(String cityName) {
        context.setSelectedCity(cityName);
        searchPage().typeInSearchField(cityName.substring(0, 3));
        searchPage().selectSuggestion(cityName);
        resultsPage().waitForResultsVisible();
    }

    @When("the user returns to the search screen")
    public void returnToSearchScreen() {
        // Navigate back to the search screen via the device back button
        context.getDriver().navigate().back();
    }

    @When("the user selects {string}")
    public void selectCity(String cityName) {
        context.setSelectedCity(cityName);
        searchPage().typeInSearchField(cityName.substring(0, 3));
        searchPage().selectSuggestion(cityName);
        resultsPage().waitForResultsVisible();
    }

    @Then("the results for {string} should be displayed")
    public void resultsShouldBeDisplayed(String cityName) {
        resultsPage().waitForResultsVisible();
        String headerText = resultsPage().getCityHeaderText();
        assertThat(headerText)
                .as("City header should show '%s' after selection", cityName)
                .containsIgnoringCase(cityName);
    }

    @Then("no data from {string} should remain visible on screen")
    public void noDataFromPreviousCityShouldRemain(String previousCity) {
        String headerText = resultsPage().getCityHeaderText();
        assertThat(headerText)
                .as("City header should NOT contain previous city '%s'", previousCity)
                .doesNotContainIgnoringCase(previousCity);
    }
}
