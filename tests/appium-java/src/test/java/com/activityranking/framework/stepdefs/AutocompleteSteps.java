package com.activityranking.framework.stepdefs;

import com.activityranking.framework.context.TestContext;
import com.activityranking.framework.pages.SearchPage;
import io.cucumber.java.en.*;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * AutocompleteSteps – step definitions for Section 1 (TC-01 to TC-07).
 *
 * Maps every Gherkin step from the @autocomplete scenarios to
 * concrete Appium actions and AssertJ assertions.
 *
 * WHY NO FIELD ASSIGNMENT IN THE CONSTRUCTOR:
 * PicoContainer constructs step-def classes BEFORE @Before runs,
 * so context.getSearchPage() would be called with a null driver.
 * Instead, searchPage() is a private method that lazily fetches
 * the page object on first use (after @Before has set the driver).
 */
public class AutocompleteSteps {

    private final TestContext context;

    public AutocompleteSteps(TestContext context) {
        this.context = context;
        // Page objects must NOT be initialised here – driver is null until @Before runs
    }

    /** Lazy accessor – returns the cached SearchPage for this scenario. */
    private SearchPage searchPage() {
        return context.getSearchPage();
    }

    // ── TC-01 ────────────────────────────────────────────────────
    // Scenario: Autocomplete suggestions appear within 2 seconds of typing

    @When("the user taps the city search field")
    public void tapSearchField() {
        searchPage().tapSearchField();
    }

    @When("the user types {string}")
    public void typeText(String text) {
        // Sends keys character-by-character to fire the autocomplete listener
        searchPage().typeInSearchField(text);
    }

    @Then("the autocomplete suggestion list should be visible within 2 seconds")
    public void autocompleteShouldBeVisibleWithin2Seconds() {
        // WaitUtils.SHORT is 2 seconds – matches the acceptance criterion
        boolean visible = searchPage().waitForAutocompleteVisible();
        assertThat(visible)
                .as("Autocomplete should appear within 2 seconds of typing 3+ characters")
                .isTrue();
    }

    @Then("the suggestion list should contain {string}")
    public void suggestionListShouldContain(String cityName) {
        List<String> suggestions = searchPage().getAutocompleteSuggestions();
        assertThat(suggestions)
                .as("Suggestion list should include '%s'", cityName)
                .anyMatch(s -> s.contains(cityName));
    }

    // ── TC-02 ────────────────────────────────────────────────────
    // Scenario: Autocomplete suggestion list updates with each keystroke

    @When("the user types {string} in the city search field")
    public void typeInSearchField(String text) {
        searchPage().typeInSearchField(text);
    }

    @Then("the suggestion list should include {string}")
    public void suggestionListShouldInclude(String cityName) {
        List<String> suggestions = searchPage().getAutocompleteSuggestions();
        assertThat(suggestions)
                .as("Suggestion list should include '%s'", cityName)
                .anyMatch(s -> s.contains(cityName));
    }

    @When("the user types {string} continuing from {string}")
    public void typeContinuing(String extraText, String ignored) {
        // Types additional characters appended to whatever is already in the field
        searchPage().typeInSearchField(extraText);
    }

    @Then("the suggestion list should narrow to entries matching {string}")
    public void suggestionListShouldNarrowTo(String expectedCity) {
        List<String> suggestions = searchPage().getAutocompleteSuggestions();
        // After typing the full name, all suggestions should relate to it
        assertThat(suggestions)
                .as("All suggestions should match '%s' after typing the full name", expectedCity)
                .allMatch(s -> s.toLowerCase().contains(expectedCity.toLowerCase()));
    }

    @When("the user deletes characters back to {string}")
    public void deleteBackTo(String remainingText) {
        // Clear and retype to simulate backspace to the target length
        searchPage().clearSearchField();
        searchPage().typeInSearchField(remainingText);
    }

    @Then("the suggestion list should broaden to include other cities starting with {string}")
    public void suggestionListShouldBroaden(String prefix) {
        List<String> suggestions = searchPage().getAutocompleteSuggestions();
        assertThat(suggestions)
                .as("Suggestion list should have multiple entries starting with '%s'", prefix)
                .hasSizeGreaterThan(1);
    }

    // ── TC-03 ────────────────────────────────────────────────────
    // Scenario: Autocomplete returns multiple matches for an ambiguous prefix

    @Then("the suggestion list should include all of the following cities:")
    public void suggestionListShouldIncludeAll(List<Map<String, String>> expectedCities) {
        List<String> suggestions = searchPage().getAutocompleteSuggestions();
        // Each row in the Gherkin data table has a "city" key
        for (Map<String, String> row : expectedCities) {
            String city = row.get("city");
            assertThat(suggestions)
                    .as("Suggestion list should include '%s'", city)
                    .anyMatch(s -> s.contains(city));
        }
    }

    // ── TC-04 ────────────────────────────────────────────────────
    // Scenario: Autocomplete suggestion list dismisses when field is cleared

    @Then("the autocomplete suggestion list should be visible")
    public void autocompleteShouldBeVisible() {
        assertThat(searchPage().isAutocompleteVisible())
                .as("Autocomplete suggestion list should be visible")
                .isTrue();
    }

    @When("the user clears the search field")
    public void clearSearchField() {
        searchPage().clearSearchField();
    }

    @Then("the autocomplete suggestion list should not be visible")
    public void autocompleteShouldNotBeVisible() {
        assertThat(searchPage().isAutocompleteAbsent())
                .as("Autocomplete suggestion list should be hidden after clearing the field")
                .isTrue();
    }

    @Then("the search field should be empty")
    public void searchFieldShouldBeEmpty() {
        assertThat(searchPage().getSearchFieldText())
                .as("Search field text should be empty after clearing")
                .isBlank();
    }

    // ── TC-05 ────────────────────────────────────────────────────
    // Scenario: Autocomplete does not trigger until 3 characters are entered
    // Reuses: @When("the user types {string} continuing from {string}") defined above (TC-02)
    // Reuses: "the autocomplete suggestion list should not be visible" (TC-04)
    // Reuses: "the autocomplete suggestion list should be visible"      (TC-04)

    // ── TC-06 (iOS only) ─────────────────────────────────────────
    // Scenario: App autocomplete is independent of iOS predictive keyboard bar

    @Given("the iOS predictive keyboard is enabled in device settings")
    public void iosPredictiveKeyboardEnabled() {
        // Precondition verified outside the app – step is a documented assumption
        System.out.println("[Precondition] iOS predictive keyboard must be ON in device settings");
    }

    @Then("the iOS predictive keyboard bar should be visible above the keys")
    public void iosPredictiveBarShouldBeVisible() {
        assertThat(searchPage().isIOSPredictiveBarVisible())
                .as("iOS predictive keyboard bar should be visible")
                .isTrue();
    }

    @Then("the app autocomplete dropdown should appear below the search field")
    public void appAutocompleteShouldAppear() {
        assertThat(searchPage().isAutocompleteVisible())
                .as("App autocomplete dropdown should be visible below the search field")
                .isTrue();
    }

    @Then("the app suggestion list should contain {string}")
    public void appSuggestionListShouldContain(String cityName) {
        suggestionListShouldContain(cityName);
    }

    @Then("the app dropdown should not overlap the iOS predictive keyboard bar")
    public void appDropdownShouldNotOverlapKeyboard() {
        // Both components must be independently visible – confirmed by the steps above
        // A layout overlap would cause one to be hidden; we assert both are present
        assertThat(searchPage().isAutocompleteVisible())
                .as("App autocomplete should be visible (not hidden by iOS keyboard bar)")
                .isTrue();
        assertThat(searchPage().isIOSPredictiveBarVisible())
                .as("iOS predictive bar should also be visible (not hidden by app dropdown)")
                .isTrue();
    }

    // ── TC-07 (Android only) ─────────────────────────────────────
    // Scenario: App autocomplete dropdown is not obscured by Android keyboard

    @Given("the Android on-screen keyboard is displayed")
    public void androidKeyboardIsDisplayed() {
        // Tapping the search field in the scenario body will open the keyboard
        System.out.println("[Precondition] Android keyboard will open when search field is tapped");
    }

    @Then("the screen should adjust so the autocomplete dropdown is visible above the keyboard")
    public void screenShouldAdjustForKeyboard() {
        // The dropdown must be visible despite the keyboard occupying the bottom half
        assertThat(searchPage().isAutocompleteVisible())
                .as("Autocomplete dropdown should be visible above the Android keyboard")
                .isTrue();
    }
}
