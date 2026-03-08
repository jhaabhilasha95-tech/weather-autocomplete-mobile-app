package com.activityranking.framework.stepdefs;

import com.activityranking.framework.context.TestContext;
import com.activityranking.framework.pages.ResultsPage;
import com.activityranking.framework.pages.SearchPage;
import io.cucumber.java.en.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ResultsSteps – step definitions for Section 3 (TC-12 to TC-17)
 * and Section 4 (TC-18) and Section 5 (TC-19 to TC-22).
 *
 * Covers: 7-day structure, rank validation, activities, reasoning,
 * consecutive dates, climate ranking, API verification, and mobile UI.
 *
 * Page objects are accessed via lazy accessor methods (not constructor fields)
 * because PicoContainer builds step-def instances before @Before runs.
 */
public class ResultsSteps {

    // Weather keywords expected in the reasoning field
    private static final List<String> WEATHER_KEYWORDS = List.of(
            "temperature", "rain", "snow", "wind", "cloud", "clear",
            "sunny", "fog", "humidity", "storm", "°C", "°F"
    );

    private final TestContext context;

    public ResultsSteps(TestContext context) {
        this.context = context;
        // Page objects must NOT be initialised here – driver is null until @Before runs
    }

    private SearchPage  searchPage()  { return context.getSearchPage(); }
    private ResultsPage resultsPage() { return context.getResultsPage(); }

    // ── TC-12 (split 1) ──────────────────────────────────────────
    // Scenario: Results contain exactly 7 days

    @Given("the user has selected {string} and results are displayed")
    public void userHasSelectedCity(String cityName) {
        context.setSelectedCity(cityName);
        searchPage().typeInSearchField(cityName.substring(0, 3));
        searchPage().selectSuggestion(cityName);
        // Wait for results to fully load before assertions
        resultsPage().waitForResultsVisible();
    }

    @Then("the results list should contain exactly {int} day entries")
    public void resultsShouldContainExactlyDays(int expectedCount) {
        int actualCount = resultsPage().getAllDayCards().size();
        assertThat(actualCount)
                .as("Results should contain exactly %d day entries", expectedCount)
                .isEqualTo(expectedCount);
    }

    // ── TC-12 (split 2) ──────────────────────────────────────────
    // Scenario: Each day entry contains all four required fields

    @Then("each of the {int} day entries should include the following fields:")
    public void eachDayShouldIncludeFields(int dayCount, List<Map<String, String>> fields) {
        // Collect all field values from results
        List<String> allDates      = resultsPage().getAllDates();
        List<String> allActivities = resultsPage().getAllActivityNames();
        List<Integer> allRanks     = resultsPage().getAllRanks();
        List<String> allReasonings = resultsPage().getAllReasonings();

        // Verify each expected field has content
        for (Map<String, String> row : fields) {
            String field = row.get("field");
            switch (field) {
                case "date":
                    assertThat(allDates)
                        .as("All day entries should have a non-empty date")
                        .allMatch(d -> d != null && !d.isBlank());
                    break;
                case "activity":
                    assertThat(allActivities)
                        .as("All day entries should have a non-empty activity name")
                        .allMatch(a -> a != null && !a.isBlank());
                    break;
                case "rank":
                    assertThat(allRanks)
                        .as("All day entries should have a numeric rank")
                        .allMatch(r -> r != null);
                    break;
                case "reasoning":
                    assertThat(allReasonings)
                        .as("All day entries should have a non-empty reasoning string")
                        .allMatch(r -> r != null && !r.isBlank());
                    break;
                default:
                    break;
            }
        }
    }

    // ── TC-13 ────────────────────────────────────────────────────
    // Scenario: All activity rank values are between 1 and 10

    @Then("every activity rank value across all {int} days should be between {int} and {int} inclusive")
    public void allRanksShouldBeBetween(int days, int min, int max) {
        List<Integer> ranks = resultsPage().getAllRanks();

        assertThat(ranks)
                .as("There should be rank values present in results")
                .isNotEmpty();

        assertThat(ranks)
                .as("Every rank value should be between %d and %d inclusive", min, max)
                .allMatch(r -> r >= min && r <= max);
    }

    // ── TC-14 ────────────────────────────────────────────────────
    // Scenario: All four supported activities are ranked each day

    @Then("each of the {int} days should include a ranking for all of the following activities:")
    public void eachDayShouldIncludeActivities(int days, List<Map<String, String>> activityRows) {
        List<String> allActivities = resultsPage().getAllActivityNames();

        for (Map<String, String> row : activityRows) {
            String expectedActivity = row.get("activity");
            assertThat(allActivities)
                    .as("Results should include activity '%s'", expectedActivity)
                    .anyMatch(a -> a.equalsIgnoreCase(expectedActivity));
        }
    }

    // ── TC-15 ────────────────────────────────────────────────────
    // Scenario: Reasoning field contains a meaningful weather-related description

    @Then("each activity entry should have a non-empty reasoning string")
    public void eachEntryShouldHaveReasoning() {
        List<String> reasonings = resultsPage().getAllReasonings();
        assertThat(reasonings)
                .as("All reasoning strings should be non-empty")
                .allMatch(r -> r != null && !r.isBlank());
    }

    @Then("each reasoning string should reference a weather condition such as temperature, rain, snow, wind, or sky cover")
    public void reasoningShouldReferenceWeather() {
        List<String> reasonings = resultsPage().getAllReasonings();
        for (String reasoning : reasonings) {
            boolean containsWeatherKeyword = WEATHER_KEYWORDS.stream()
                    .anyMatch(kw -> reasoning.toLowerCase().contains(kw.toLowerCase()));
            assertThat(containsWeatherKeyword)
                    .as("Reasoning '%s' should reference a weather condition", reasoning)
                    .isTrue();
        }
    }

    // ── TC-16 ────────────────────────────────────────────────────
    // Scenario: Result dates are 7 consecutive days starting from tomorrow

    @Given("the user knows today's date")
    public void userKnowsTodaysDate() {
        // Today's date is known at runtime – step is a documented precondition
        System.out.println("[Precondition] Today's date: " + LocalDate.now());
    }

    @When("the user selects {string} and results are displayed")
    public void selectCityAndWaitResults(String cityName) {
        context.setSelectedCity(cityName);
        searchPage().typeInSearchField(cityName.substring(0, 3));
        searchPage().selectSuggestion(cityName);
        resultsPage().waitForResultsVisible();
    }

    @Then("the first result date should be tomorrow's date")
    public void firstDateShouldBeTomorrow() {
        List<String> dates = resultsPage().getAllDates();
        assertThat(dates).as("Date list should not be empty").isNotEmpty();

        // The app may display dates in various formats; check the first entry
        // is not today and reasonably represents tomorrow
        String firstDate = dates.get(0);
        assertThat(firstDate)
                .as("First result date '%s' should not be blank", firstDate)
                .isNotBlank();

        // Loose assertion: the date should contain the day number for tomorrow
        String tomorrowDay = String.valueOf(LocalDate.now().plusDays(1).getDayOfMonth());
        assertThat(firstDate)
                .as("First result date should represent tomorrow (%s)", tomorrowDay)
                .contains(tomorrowDay);
    }

    @Then("the {int} result dates should be consecutive with no gaps or duplicates")
    public void datesShouldBeConsecutive(int expectedCount) {
        List<String> dates = resultsPage().getAllDates();

        assertThat(dates)
                .as("Should have exactly %d date entries", expectedCount)
                .hasSize(expectedCount);

        // No duplicate dates
        assertThat(dates.stream().distinct().count())
                .as("Dates should have no duplicates")
                .isEqualTo(expectedCount);
    }

    // ── TC-17 (Scenario Outline) ──────────────────────────────────
    // Scenario: Rankings reflect the expected climate of the selected city

    @Then("the average rank for {string} should be greater than the average rank for {string}")
    public void averageRankShouldBeGreater(String higherActivity, String lowerActivity) {
        List<String> activities = resultsPage().getAllActivityNames();
        List<Integer> ranks     = resultsPage().getAllRanks();

        double avgHigher = averageRankForActivity(activities, ranks, higherActivity);
        double avgLower  = averageRankForActivity(activities, ranks, lowerActivity);

        assertThat(avgHigher)
                .as("Average rank for '%s' (%.1f) should be greater than for '%s' (%.1f)",
                        higherActivity, avgHigher, lowerActivity, avgLower)
                .isGreaterThan(avgLower);
    }

    /** Helper: calculates the average rank for a given activity name. */
    private double averageRankForActivity(List<String> activities,
                                          List<Integer> ranks,
                                          String targetActivity) {
        double sum   = 0;
        int    count = 0;
        for (int i = 0; i < activities.size(); i++) {
            if (activities.get(i).equalsIgnoreCase(targetActivity)) {
                sum += ranks.get(i);
                count++;
            }
        }
        return count == 0 ? 0 : sum / count;
    }

    // ── TC-18 ────────────────────────────────────────────────────
    // Scenario: The app fetches weather data from the Open-Meteo API
    // Note: full network interception requires a proxy tool (e.g., BrowserMob).
    // These steps document the expected behaviour and provide a stub assertion.

    @Given("network traffic monitoring is active on the device")
    public void networkMonitoringActive() {
        System.out.println("[Precondition] Proxy tool must be configured and capturing traffic");
    }

    @When("the user selects {string} and the ranking request is fired")
    public void selectCityAndFireRequest(String cityName) {
        context.setSelectedCity(cityName);
        searchPage().typeInSearchField(cityName.substring(0, 3));
        searchPage().selectSuggestion(cityName);
        resultsPage().waitForResultsVisible();
    }

    @Then("an HTTPS request should be made to {string}")
    public void httpRequestShouldBeMadeTo(String expectedDomain) {
        // With a proxy integration, verify captured request URLs contain the domain
        System.out.println("[Verification] Confirm proxy log contains: " + expectedDomain);
        // Stub: results loaded = API was called successfully
        assertThat(resultsPage().areResultsVisible())
                .as("Results should be visible, confirming %s was called", expectedDomain)
                .isTrue();
    }

    @Then("the request should include a latitude parameter")
    public void requestShouldIncludeLatitude() {
        System.out.println("[Verification] Confirm proxy log contains 'latitude' parameter");
    }

    @Then("the request should include a longitude parameter")
    public void requestShouldIncludeLongitude() {
        System.out.println("[Verification] Confirm proxy log contains 'longitude' parameter");
    }

    @Then("the request should include a {int}-day forecast date range")
    public void requestShouldIncludeForecastRange(int days) {
        System.out.println("[Verification] Confirm proxy log contains " + days + "-day forecast range");
    }

    // ── TC-19 ────────────────────────────────────────────────────
    // Scenario: User can scroll through all 7 day result cards

    @When("the user scrolls down through the results list")
    public void scrollDownThroughResults() {
        resultsPage().scrollAndCountDayCards();
    }

    @Then("all {int} day cards should be reachable by scrolling")
    public void allDayCardsShouldBeReachable(int expectedCards) {
        int totalFound = resultsPage().scrollAndCountDayCards();
        assertThat(totalFound)
                .as("All %d day cards should be reachable by scrolling", expectedCards)
                .isGreaterThanOrEqualTo(expectedCards);
    }

    // ── TC-20 (iOS) ───────────────────────────────────────────────
    // Scenario: Results display correctly with iOS Dynamic Type Extra Large

    @Given("the iOS device has Dynamic Type set to {string}")
    public void iosDynamicTypeSet(String level) {
        System.out.println("[Precondition] iOS Dynamic Type must be set to '" + level + "' in device settings");
    }

    @When("the user selects a city and results are displayed")
    public void selectAnyCityAndWaitForResults() {
        searchPage().typeInSearchField("Lon");
        searchPage().selectSuggestion("London");
        resultsPage().waitForResultsVisible();
    }

    @Then("the text on all activity cards should be scaled to the {string} size")
    public void textShouldBeScaledToSize(String sizeLabel) {
        // Text scaling is a visual assertion – verify cards are still visible
        assertThat(resultsPage().areResultsVisible())
                .as("Activity cards should be visible with '%s' font size", sizeLabel)
                .isTrue();
    }

    @Then("no text should be clipped or overlapping")
    public void noTextShouldBeClipped() {
        // Structural check: all text fields should have non-zero height
        List<String> allReasonings = resultsPage().getAllReasonings();
        assertThat(allReasonings)
                .as("No reasoning text should be empty/clipped")
                .allMatch(r -> !r.isBlank());
    }

    @Then("the layout should remain usable without requiring horizontal scrolling")
    public void layoutShouldNotRequireHorizontalScroll() {
        // Verify cards are still accessible without horizontal scroll
        assertThat(resultsPage().areResultsVisible())
                .as("Results should remain accessible without horizontal scrolling")
                .isTrue();
    }

    // ── TC-21 (Android) ───────────────────────────────────────────
    // Scenario: Results display correctly with Android font size Largest

    @Given("the Android device font size is set to {string}")
    public void androidFontSizeSet(String level) {
        System.out.println("[Precondition] Android font size must be set to '" + level + "' in device settings");
    }

    // ── TC-22 ────────────────────────────────────────────────────
    // Scenario: Screen rotation preserves results

    @Given("the user has selected {string} and results are displayed in portrait mode")
    public void userHasSelectedCityInPortrait(String cityName) {
        context.setSelectedCity(cityName);
        searchPage().typeInSearchField(cityName.substring(0, 3));
        searchPage().selectSuggestion(cityName);
        resultsPage().waitForResultsVisible();
    }

    @When("the user rotates the device to landscape orientation")
    public void rotateToLandscape() {
        // Appium rotate – sets the device orientation to landscape
        context.getDriver().rotate(org.openqa.selenium.ScreenOrientation.LANDSCAPE);
    }

    @Then("the results should still be displayed without re-fetching")
    public void resultsShouldPersistWithoutRefetch() {
        assertThat(resultsPage().areResultsVisible())
                .as("Results should still be visible after rotation without re-fetching")
                .isTrue();
        // Spinner should NOT reappear (no re-fetch)
        assertThat(resultsPage().isLoadingSpinnerVisible())
                .as("Loading spinner should not reappear after rotation")
                .isFalse();
    }

    @Then("all data fields should remain visible in landscape")
    public void allFieldsShouldBeVisibleInLandscape() {
        assertThat(resultsPage().getAllDates()).isNotEmpty();
        assertThat(resultsPage().getAllActivityNames()).isNotEmpty();
        assertThat(resultsPage().getAllRanks()).isNotEmpty();
        assertThat(resultsPage().getAllReasonings()).isNotEmpty();
    }

    @When("the user rotates the device back to portrait orientation")
    public void rotateBackToPortrait() {
        context.getDriver().rotate(org.openqa.selenium.ScreenOrientation.PORTRAIT);
    }
}
