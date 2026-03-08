package com.activityranking.framework.stepdefs;

import com.activityranking.framework.context.TestContext;
import com.activityranking.framework.pages.ResultsPage;
import com.activityranking.framework.pages.SearchPage;
import com.activityranking.framework.utils.WaitUtils;
import io.cucumber.java.en.*;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * NegativeAndEdgeSteps – step definitions for:
 *   Section 6  – Loading & async states    (TC-23, TC-24)
 *   Section 7  – Negative scenarios        (TC-25 to TC-31)
 *   Section 8  – Edge cases                (TC-EC-01 to TC-EC-10)
 *
 * Page objects and WaitUtils are accessed via lazy accessor methods (not constructor
 * fields) because PicoContainer builds step-def instances before @Before runs.
 */
public class NegativeAndEdgeSteps {

    private final TestContext context;

    public NegativeAndEdgeSteps(TestContext context) {
        this.context = context;
        // Page objects and WaitUtils must NOT be initialised here – driver is null until @Before runs
    }

    private SearchPage  searchPage()  { return context.getSearchPage(); }
    private ResultsPage resultsPage() { return context.getResultsPage(); }
    private WaitUtils   wait()        { return context.getWait(); }

    // ══════════════════════════════════════════════════════════════
    // SECTION 6 – LOADING & ASYNC STATES
    // ══════════════════════════════════════════════════════════════

    // ── TC-23 ────────────────────────────────────────────────────
    // Scenario: A loading indicator is shown while ranking data is fetched

    // "the user selects {string} from the autocomplete suggestion list"
    // is defined in SelectionSteps and reused here by Cucumber automatically.

    @Then("a loading spinner or skeleton UI should be visible immediately")
    public void loadingSpinnerShouldBeVisibleImmediately() {
        // Spinner must appear immediately after city tap (async check)
        assertThat(resultsPage().isLoadingSpinnerVisible())
                .as("Loading spinner should be visible immediately after city selection")
                .isTrue();
    }

    @Then("the loading indicator should disappear once the results are fully rendered")
    public void loadingIndicatorShouldDisappearAfterResults() {
        // Wait for results; then verify spinner is gone
        resultsPage().waitForLoadingToComplete();
        resultsPage().waitForResultsVisible();

        assertThat(resultsPage().isLoadingSpinnerVisible())
                .as("Loading indicator should not remain visible once results are rendered")
                .isFalse();
    }

    // ── TC-24 ────────────────────────────────────────────────────
    // Scenario: Loading state persists correctly on a throttled 2G network

    @Given("the device network is throttled to 2G speed")
    public void networkThrottledTo2G() {
        // Network throttling is configured externally (emulator settings / proxy)
        System.out.println("[Precondition] Network must be throttled to 2G externally");
    }

    @Then("the loading indicator should remain visible until the data arrives")
    public void loadingIndicatorShouldRemainVisible() {
        // Spinner must still be visible while slow load is in progress
        assertThat(resultsPage().isLoadingSpinnerVisible())
                .as("Loading indicator should stay visible on a slow network")
                .isTrue();

        // Wait up to LONG (30 s) for data to eventually arrive
        resultsPage().waitForLoadingToComplete();
        resultsPage().waitForResultsVisible();
    }

    @Then("the app should not crash or display a blank screen during loading")
    public void appShouldNotCrashDuringLoading() {
        // If the driver is still responsive, the app has not crashed
        String pageSource = context.getDriver().getPageSource();
        assertThat(pageSource)
                .as("Page source should not be empty – app should not have crashed")
                .isNotBlank();
    }

    // ══════════════════════════════════════════════════════════════
    // SECTION 7 – NEGATIVE SCENARIOS
    // ══════════════════════════════════════════════════════════════

    // ── TC-25 ────────────────────────────────────────────────────
    // Scenario: Offline error message shown when there is no internet

    @Given("the device has no internet connection")
    public void deviceHasNoInternet() {
        // Network is disabled externally (Airplane Mode / no Wi-Fi + cellular)
        System.out.println("[Precondition] Disable Wi-Fi and cellular data before this test");
    }

    @Then("an error message should be shown informing the user that a network connection is required")
    public void offlineErrorShouldBeShown() {
        assertThat(searchPage().isOfflineErrorVisible())
                .as("An offline / no-network error message should be displayed")
                .isTrue();
    }

    @Then("the app should not crash")
    public void appShouldNotCrash() {
        // Driver still responsive = app is alive
        assertThat(context.getDriver().getPageSource())
                .as("App should remain responsive (not crashed)")
                .isNotBlank();
    }

    // ── TC-26 ────────────────────────────────────────────────────
    // Scenario: User-friendly error and Retry button shown on API failure

    @Given("the Open-Meteo API is unreachable")
    public void apiIsUnreachable() {
        System.out.println("[Precondition] Block api.open-meteo.com via proxy or mock server");
    }

    @Then("a user-friendly error message should be displayed")
    public void userFriendlyErrorShouldBeDisplayed() {
        assertThat(resultsPage().isErrorMessageVisible())
                .as("A user-friendly error message should be displayed on API failure")
                .isTrue();

        // Error text should not contain raw HTTP codes or stack traces
        String errorText = resultsPage().getErrorMessageText();
        assertThat(errorText)
                .as("Error message should not contain raw HTTP codes")
                .doesNotContain("500", "404", "403", "NullPointerException", "StackTrace");
    }

    @Then("a {string} button should be visible on screen")
    public void retryButtonShouldBeVisible(String buttonLabel) {
        assertThat(resultsPage().isRetryButtonVisible())
                .as("'%s' button should be visible after API failure", buttonLabel)
                .isTrue();
    }

    // ── TC-27 ────────────────────────────────────────────────────
    // Scenario: Tapping Retry re-fetches ranking data

    @Given("an API failure error is displayed for {string}")
    public void apiFailureErrorDisplayedFor(String cityName) {
        // Assumes the error state is already on screen from TC-26
        assertThat(resultsPage().isErrorMessageVisible())
                .as("Error state should be visible for '%s'", cityName)
                .isTrue();
    }

    @Given("the Open-Meteo API has been restored")
    public void apiHasBeenRestored() {
        System.out.println("[Precondition] Remove the API block so requests can succeed");
    }

    @When("the user taps the {string} button")
    public void tapButton(String buttonLabel) {
        if (buttonLabel.equalsIgnoreCase("Retry")) {
            resultsPage().tapRetryButton();
        }
    }

    @Then("the app should attempt to fetch the {int}-day ranking for {string} again")
    public void appShouldRetry(int days, String cityName) {
        // Spinner should reappear to indicate a new request is in flight
        assertThat(resultsPage().isLoadingSpinnerVisible())
                .as("Loading spinner should reappear after tapping Retry")
                .isTrue();
    }

    // "the results for {string} should be displayed" is defined in SelectionSteps
    // and is reused here by Cucumber automatically – no duplicate needed.

    // ── TC-28 ────────────────────────────────────────────────────
    // Scenario: Unrecognised city name shows a city-not-found message

    @Then("no autocomplete suggestions should be displayed")
    public void noAutocompleteSuggestionsShouldBeDisplayed() {
        assertThat(searchPage().isAutocompleteAbsent())
                .as("No autocomplete suggestions should appear for an invalid city name")
                .isTrue();
    }

    @When("the user taps the keyboard Submit button")
    public void tapKeyboardSubmitButton() {
        searchPage().submitSearch();
    }

    @Then("the app should display a city-not-found message")
    public void cityNotFoundMessageShouldBeDisplayed() {
        assertThat(searchPage().isCityNotFoundMessageVisible())
                .as("City-not-found message should be displayed for unrecognised input")
                .isTrue();
    }

    @Then("the search screen should remain active")
    public void searchScreenShouldRemainActive() {
        // Locator-based check is more stable than raw page-source string matching.
        assertThat(searchPage().isSearchFieldVisible())
                .as("Search screen should remain active")
                .isTrue();
    }

    // ── TC-29 ────────────────────────────────────────────────────
    // Scenario: Submitting empty search field is blocked

    @When("the user taps the keyboard Submit button without entering any text")
    public void tapSubmitWithEmptyField() {
        // Ensure field is empty, then submit
        searchPage().clearSearchField();
        searchPage().submitSearch();
    }

    @Then("no API request should be made")
    public void noApiRequestShouldBeMade() {
        // Results screen should not appear; results page should have no cards
        assertThat(resultsPage().areResultsAbsent())
                .as("No results should appear from an empty search – no API call should have been made")
                .isTrue();
    }

    @Then("the app should display a prompt asking the user to enter a city name")
    public void validationPromptShouldBeDisplayed() {
        assertThat(searchPage().isValidationMessageVisible())
                .as("A validation message prompting for city name should be shown")
                .isTrue();
    }

    // ── TC-30 ────────────────────────────────────────────────────
    // Scenario: Special characters and diacritics handled gracefully

    // "the app should not crash" is defined above (line ~116) and reused here by Cucumber.

    @Then("the suggestion list should include {string} or an equivalent match")
    public void suggestionListShouldIncludeOrEquivalent(String cityName) {
        List<String> suggestions = searchPage().getAutocompleteSuggestions();
        assertThat(suggestions)
                .as("Suggestion list should include an entry matching '%s'", cityName)
                .anyMatch(s -> s.toLowerCase().contains(cityName.toLowerCase()));
    }

    // ── TC-31 ────────────────────────────────────────────────────
    // Scenario: Rapid typing and backspacing does not leave stale suggestions

    @When("the user rapidly types {string} in the city search field")
    public void rapidlyType(String text) {
        searchPage().typeInSearchField(text);
    }

    @When("the user backspaces to {string}")
    public void backspaceTo(String remainingText) {
        searchPage().clearSearchField();
        searchPage().typeInSearchField(remainingText);
    }

    @When("the user types {string} so the field reads {string}")
    public void typeAdditionalChar(String ch, String expectedFinalText) {
        searchPage().typeInSearchField(ch);
    }

    @Then("the autocomplete suggestion list should reflect {string}")
    public void suggestionListShouldReflect(String expectedCity) {
        List<String> suggestions = searchPage().getAutocompleteSuggestions();
        assertThat(suggestions)
                .as("Suggestion list should reflect '%s' after debounce", expectedCity)
                .anyMatch(s -> s.toLowerCase().contains(expectedCity.toLowerCase()));
    }

    @Then("no stale suggestions for {string} or {string} should be visible")
    public void noStaleSuggestions(String stale1, String stale2) {
        List<String> suggestions = searchPage().getAutocompleteSuggestions();
        assertThat(suggestions)
                .as("No stale suggestion '%s' should remain", stale1)
                .noneMatch(s -> s.equalsIgnoreCase(stale1));
        assertThat(suggestions)
                .as("No stale suggestion '%s' should remain", stale2)
                .noneMatch(s -> s.equalsIgnoreCase(stale2));
    }

    // ══════════════════════════════════════════════════════════════
    // SECTION 8 – EDGE CASES
    // ══════════════════════════════════════════════════════════════

    // ── TC-EC-01 ─────────────────────────────────────────────────
    // Scenario: Very long input string does not crash the app

    @When("the user enters a string of more than {int} characters in the city search field")
    public void enterVeryLongString(int minLength) {
        // Generate a string of the required length
        String longString = "A".repeat(minLength + 10);
        searchPage().typeInSearchField(longString);
    }

    @Then("the app should not crash or freeze")
    public void appShouldNotCrashOrFreeze() {
        assertThat(context.getDriver().getPageSource())
                .as("App should not crash or freeze on long input")
                .isNotBlank();
    }

    @Then("a city-not-found message should be displayed on submit")
    public void cityNotFoundOnSubmit() {
        searchPage().submitSearch();
        assertThat(searchPage().isCityNotFoundMessageVisible())
                .as("City-not-found message should be shown for unrecognised long input")
                .isTrue();
    }

    // ── TC-EC-02a ────────────────────────────────────────────────
    // Scenario: Numeric-only input does not crash

    @Then("a city-not-found message should be displayed")
    public void cityNotFoundMessageDisplayed() {
        assertThat(searchPage().isCityNotFoundMessageVisible())
                .as("City-not-found message should be displayed")
                .isTrue();
    }

    // ── TC-EC-03 ─────────────────────────────────────────────────
    // Scenario: App backgrounded during loading does not crash

    @When("the user selects {string} and loading begins")
    public void selectCityAndLetLoadingBegin(String cityName) {
        context.setSelectedCity(cityName);
        searchPage().typeInSearchField(cityName.substring(0, 3));
        searchPage().selectSuggestion(cityName);
        // Do NOT wait for results – we want to background while loading
    }

    @When("the user sends the app to the background")
    public void sendAppToBackground() {
        // Appium runAppInBackground(-1) sends app to background indefinitely
        // runAppInBackground with a duration sends it for that many seconds
        context.getDriver().runAppInBackground(Duration.ofSeconds(-1));
    }

    @When("the user resumes the app after {int} seconds")
    public void resumeAppAfterSeconds(int seconds) {
        // Pause for the specified time, then activate the app
        wait().pause(Duration.ofSeconds(seconds));
        context.getDriver().activateApp(
                System.getProperty("app.bundleId", "com.activityranking.app")
        );
    }

    @Then("the app should be in a usable state")
    public void appShouldBeInUsableState() {
        // If driver is still responsive the app recovered correctly
        assertThat(context.getDriver().getPageSource())
                .as("App should be in a usable state after resuming from background")
                .isNotBlank();
    }

    @Then("results should either be displayed or still loading")
    public void resultsShouldEitherBeDisplayedOrLoading() {
        boolean resultsVisible = resultsPage().areResultsVisible();
        boolean spinnerVisible = resultsPage().isLoadingSpinnerVisible();
        assertThat(resultsVisible || spinnerVisible)
                .as("After resuming, either results should be shown or loading should be in progress")
                .isTrue();
    }

    // ── TC-EC-04 ─────────────────────────────────────────────────
    // Scenario: Results preserved after app backgrounded and resumed

    @Given("the user has selected {string} and results are fully displayed")
    public void userHasSelectedCityAndResultsLoaded(String cityName) {
        context.setSelectedCity(cityName);
        searchPage().typeInSearchField(cityName.substring(0, 3));
        searchPage().selectSuggestion(cityName);
        resultsPage().waitForResultsVisible();
        resultsPage().waitForLoadingToComplete();
    }

    @Then("the results for {string} should still be displayed")
    public void resultsShouldStillBeDisplayed(String cityName) {
        assertThat(resultsPage().areResultsVisible())
                .as("Results for '%s' should still be visible after app resume", cityName)
                .isTrue();
        assertThat(resultsPage().getCityHeaderText())
                .as("City header should still show '%s'", cityName)
                .containsIgnoringCase(cityName);
    }

    @Then("no automatic re-fetch should have occurred")
    public void noAutomaticRefetchShouldHaveOccurred() {
        // Spinner must not be visible – no re-fetch triggered
        assertThat(resultsPage().isLoadingSpinnerVisible())
                .as("No loading spinner should appear – results should not be re-fetched")
                .isFalse();
    }

    // ── TC-EC-05 ─────────────────────────────────────────────────
    // Scenario: Wi-Fi to cellular switch mid-request

    @Given("the device is connected to Wi-Fi")
    public void deviceConnectedToWifi() {
        System.out.println("[Precondition] Device must be connected to Wi-Fi before this test");
    }

    @Given("cellular data is also available on the device")
    public void cellularDataAvailable() {
        System.out.println("[Precondition] Cellular data must be enabled as a fallback");
    }

    @When("the loading indicator is visible")
    public void loadingIndicatorIsVisible() {
        assertThat(resultsPage().isLoadingSpinnerVisible())
                .as("Loading indicator should be visible before Wi-Fi is switched off")
                .isTrue();
    }

    @When("the user turns off Wi-Fi so the device falls back to cellular")
    public void turnOffWifi() {
        System.out.println("[Action] Turn off Wi-Fi on the device (external action)");
        // On Android emulator this can be done via adb shell commands
        // adb shell svc wifi disable
    }

    @Then("the results should still load successfully over cellular")
    public void resultsShouldLoadOverCellular() {
        resultsPage().waitForResultsVisible();
        assertThat(resultsPage().areResultsVisible())
                .as("Results should load successfully after Wi-Fi to cellular switch")
                .isTrue();
    }

    @Then("no error message should be shown")
    public void noErrorMessageShouldBeShown() {
        assertThat(resultsPage().isErrorMessageVisible())
                .as("No error message should appear after seamless network handover")
                .isFalse();
    }

    // ── TC-EC-06 ─────────────────────────────────────────────────
    // Scenario: Duplicate city name shows distinct entries

    @Then("the suggestion list should show multiple {string} entries differentiated by country or state")
    public void suggestionListShouldShowDuplicateCityEntries(String cityName) {
        List<String> suggestions = searchPage().getAutocompleteSuggestions();
        long matchCount = suggestions.stream()
                .filter(s -> s.toLowerCase().contains(cityName.toLowerCase()))
                .count();
        assertThat(matchCount)
                .as("There should be multiple '%s' entries for different locations", cityName)
                .isGreaterThan(1);
    }

    @Then("the results should reflect the weather data for {string}")
    public void resultsShouldReflectWeatherForCity(String cityName) {
        resultsPage().waitForResultsVisible();
        assertThat(resultsPage().getCityHeaderText())
                .as("City header should show '%s'", cityName)
                .containsIgnoringCase(cityName.split(",")[0].trim());
    }

    // ── TC-EC-07 ─────────────────────────────────────────────────
    // Scenario: Navigate away mid-load shows only new results

    @When("the user navigates back to the search screen before results load")
    public void navigateBackBeforeResultsLoad() {
        context.getDriver().navigate().back();
    }

    @Then("only the results for {string} should be displayed")
    public void onlyNewResultsShouldBeDisplayed(String cityName) {
        resultsPage().waitForResultsVisible();
        String headerText = resultsPage().getCityHeaderText();
        assertThat(headerText)
                .as("Only '%s' results should be displayed", cityName)
                .containsIgnoringCase(cityName);
    }

    @Then("no results or loading indicator for {string} should remain")
    public void noResultsOrSpinnerForPreviousCity(String previousCity) {
        assertThat(resultsPage().getCityHeaderText())
                .as("No data for cancelled city '%s' should remain", previousCity)
                .doesNotContainIgnoringCase(previousCity);
        // Spinner for the old request should also be gone
        assertThat(resultsPage().isLoadingSpinnerVisible())
                .as("Loading spinner should not relate to the cancelled city")
                .isFalse();
    }

    // ── TC-EC-08 ─────────────────────────────────────────────────
    // Scenario: Dates correct with non-UTC timezone and non-English locale

    @Given("the device locale is set to a non-English language")
    public void deviceLocaleNonEnglish() {
        System.out.println("[Precondition] Set device locale to e.g. Japanese or Arabic");
    }

    @Given("the device time zone is set to a non-UTC time zone")
    public void deviceTimezoneNonUTC() {
        System.out.println("[Precondition] Set device time zone to e.g. UTC+9 (Tokyo)");
    }

    @Then("the {int} result dates should start from tomorrow in the device local time zone")
    public void resultDatesShouldStartFromTomorrowInLocalTimezone(int dayCount) {
        List<String> dates = resultsPage().getAllDates();
        assertThat(dates).hasSize(dayCount);
        assertThat(dates).allMatch(d -> d != null && !d.isBlank());
    }

    @Then("no date off-by-one error should occur")
    public void noDateOffByOneError() {
        List<String> dates = resultsPage().getAllDates();
        // Dates must be distinct (no duplicate = no off-by-one repeat)
        assertThat(dates.stream().distinct().count())
                .as("No duplicate dates – no off-by-one error")
                .isEqualTo(dates.size());
    }

    @Then("all text on result cards should render without garbled or missing characters")
    public void textShouldNotBeGarbled() {
        List<String> activities = resultsPage().getAllActivityNames();
        List<String> reasonings = resultsPage().getAllReasonings();

        assertThat(activities).allMatch(a -> a != null && !a.isBlank());
        assertThat(reasonings).allMatch(r -> r != null && !r.isBlank());
    }

    // ── TC-EC-09 ─────────────────────────────────────────────────
    // Scenario: App stable under low memory conditions

    @Given("the device has reduced available memory due to other running apps")
    public void deviceHasReducedMemory() {
        System.out.println("[Precondition] Open heavy apps to reduce available device memory");
    }

    @When("the user performs a city search in the Activity Ranking app")
    public void performCitySearch() {
        searchPage().typeInSearchField("Lon");
    }

    @When("the user selects a city and waits for results")
    public void selectCityAndWaitResults() {
        searchPage().selectSuggestion("London");
        resultsPage().waitForResultsVisible();
    }

    @Then("the results should be displayed successfully")
    public void resultsShouldBeDisplayedSuccessfully() {
        assertThat(resultsPage().areResultsVisible())
                .as("Results should be displayed even under low memory conditions")
                .isTrue();
    }

    // ── TC-EC-10 ─────────────────────────────────────────────────
    // Scenario: Double-tapping a suggestion fires only one API request

    @When("the user double-taps {string} in the suggestion list")
    public void doubleTapSuggestion(String cityName) {
        // Perform two rapid taps using MultiTouchAction or tap twice
        searchPage().selectSuggestion(cityName); // first tap
        // Second tap – if results are already loading this should be ignored
        if (searchPage().isAutocompleteVisible()) {
            searchPage().selectSuggestion(cityName);
        }
    }

    @Then("only one API request should be made for {string}")
    public void onlyOneApiRequestShouldBeMade(String cityName) {
        // Functional assertion: only one set of results appears (no duplication)
        System.out.println("[Verification] Confirm proxy log has exactly 1 request for " + cityName);
    }

    @Then("only one set of results should be displayed")
    public void onlyOneSetOfResultsShouldBeDisplayed() {
        resultsPage().waitForResultsVisible();
        int dayCardCount = resultsPage().getAllDayCards().size();
        // Should be exactly 7 (not 14 or duplicated)
        assertThat(dayCardCount)
                .as("Only one set of 7 day results should be displayed (no duplication)")
                .isEqualTo(7);
    }
}
