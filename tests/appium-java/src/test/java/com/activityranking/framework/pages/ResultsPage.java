package com.activityranking.framework.pages;

import com.activityranking.framework.utils.WaitUtils;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * ════════════════════════════════════════════════════════════════
 * ResultsPage  –  Page Object for the 7-Day Ranking Results Screen
 * ════════════════════════════════════════════════════════════════
 *
 * Extends BasePage to inherit:
 *   • driver / wait fields
 *   • tap(), getText(), isVisible(), isAbsent()
 *   • scrollDown(), swipe(), platformLocator()
 *
 * This page only contains:
 *   • Locators specific to the results screen
 *   • Actions specific to the results screen
 *   • State checks specific to the results screen
 *
 * Locator strategy:
 *   Accessibility IDs  →  primary (cross-platform)
 *   XPath              →  only for dynamic text where AccessibilityId
 *                         is not available (e.g., matching city header text)
 * ════════════════════════════════════════════════════════════════
 */
public class ResultsPage extends BasePage {

    // ════════════════════════════════════════════════════════════
    // LOCATORS  –  all in one place, easy to maintain
    // ════════════════════════════════════════════════════════════

    // Loading spinner / skeleton shown while data is being fetched
    private static final By LOADING_SPINNER =
            AppiumBy.accessibilityId("loading-indicator");

    // Header label showing the selected city name above the results list
    private static final By CITY_HEADER =
            AppiumBy.accessibilityId("selected-city-header");

    // Each day card in the scrollable results list
    private static final By DAY_CARD =
            AppiumBy.accessibilityId("day-result-card");

    // Date label inside a day card
    private static final By DAY_DATE =
            AppiumBy.accessibilityId("day-date-label");

    // Activity name inside a day card (e.g., "Skiing")
    private static final By ACTIVITY_NAME =
            AppiumBy.accessibilityId("activity-name-label");

    // Rank number inside a day card (e.g., "8")
    private static final By ACTIVITY_RANK =
            AppiumBy.accessibilityId("activity-rank-label");

    // Reasoning text inside a day card (e.g., "Clear skies & 22°C")
    private static final By ACTIVITY_REASONING =
            AppiumBy.accessibilityId("activity-reasoning-label");

    // API / server error message shown when ranking fetch fails
    private static final By ERROR_MESSAGE =
            AppiumBy.accessibilityId("error-message");

    // Retry button displayed after a failed API call
    private static final By RETRY_BUTTON =
            AppiumBy.accessibilityId("retry-button");

    // ════════════════════════════════════════════════════════════
    // CONSTRUCTOR
    // ════════════════════════════════════════════════════════════

    /**
     * Calls super(driver) so BasePage initialises the shared
     * driver and WaitUtils references.
     */
    public ResultsPage(AppiumDriver driver) {
        super(driver);
    }

    // ════════════════════════════════════════════════════════════
    // LOADING STATE
    // ════════════════════════════════════════════════════════════

    /**
     * Returns true if the loading spinner is currently visible.
     * Called immediately after city selection to assert TC-23.
     * Inherits isVisible() from BasePage.
     */
    public boolean isLoadingSpinnerVisible() {
        return isVisible(LOADING_SPINNER);
    }

    /**
     * Waits until the loading spinner disappears.
     * Uses LONG timeout (30 s) to handle slow / 2G network tests (TC-24).
     */
    public void waitForLoadingToComplete() {
        wait.waitForInvisible(LOADING_SPINNER, WaitUtils.LONG);
    }

    /**
     * Waits until at least one day card appears on screen.
     * Uses MEDIUM timeout (5 s) as required by acceptance criteria (TC-08).
     */
    public void waitForResultsVisible() {
        wait.waitForMinimumElements(DAY_CARD, 1, WaitUtils.MEDIUM);
    }

    /**
     * Waits until at least one day card appears on screen using a custom timeout.
     * Useful for step definitions that parameterize SLA values in Gherkin.
     */
    public void waitForResultsVisible(Duration timeout) {
        wait.waitForMinimumElements(DAY_CARD, 1, timeout);
    }

    // ════════════════════════════════════════════════════════════
    // CITY HEADER
    // ════════════════════════════════════════════════════════════

    /**
     * Returns the text of the city header shown above the results.
     * Inherits getText() from BasePage.
     */
    public String getCityHeaderText() {
        return getText(CITY_HEADER);
    }

    // ════════════════════════════════════════════════════════════
    // DAY CARDS
    // ════════════════════════════════════════════════════════════

    /**
     * Returns all 7 day cards after waiting for them to load.
     */
    public List<WebElement> getAllDayCards() {
        return wait.waitForMinimumElements(DAY_CARD, 7, WaitUtils.MEDIUM);
    }

    /**
     * Scrolls through the results list until no new day cards appear.
     * Uses BasePage.scrollDown() and BasePage.swipe() (W3C Actions API).
     *
     * @return total number of unique day cards found
     */
    public int scrollAndCountDayCards() {
        int previousCount;
        int currentCount = driver.findElements(DAY_CARD).size();

        // Keep scrolling until the count stops growing
        do {
            previousCount = currentCount;
            scrollDown();                               // BasePage method
            wait.pause(Duration.ofMillis(400));
            currentCount = driver.findElements(DAY_CARD).size();
        } while (currentCount > previousCount);

        return currentCount;
    }

    // ════════════════════════════════════════════════════════════
    // FIELD EXTRACTION  –  used in assertions
    // ════════════════════════════════════════════════════════════

    /**
     * Returns all date strings from all day cards.
     * Inherits getAllText() from BasePage.
     */
    public List<String> getAllDates() {
        return getAllText(DAY_DATE);
    }

    /**
     * Returns all activity name strings from all day cards.
     * Inherits getAllText() from BasePage.
     */
    public List<String> getAllActivityNames() {
        return getAllText(ACTIVITY_NAME);
    }

    /**
     * Returns all rank values parsed as integers from all day cards.
     * Used to assert values are between 1 and 10 (TC-13).
     */
    public List<Integer> getAllRanks() {
        List<Integer> ranks = new ArrayList<>();
        for (WebElement el : driver.findElements(ACTIVITY_RANK)) {
            ranks.add(Integer.parseInt(el.getText().trim()));
        }
        return ranks;
    }

    /**
     * Returns all reasoning strings from all day cards.
     * Inherits getAllText() from BasePage.
     */
    public List<String> getAllReasonings() {
        return getAllText(ACTIVITY_REASONING);
    }

    // ════════════════════════════════════════════════════════════
    // ERROR STATE
    // ════════════════════════════════════════════════════════════

    /**
     * Returns true if the API error message is visible.
     * Inherits isPresent() from BasePage.
     */
    public boolean isErrorMessageVisible() {
        return isPresent(ERROR_MESSAGE);
    }

    /**
     * Returns the text of the error message.
     * Inherits getText() from BasePage.
     */
    public String getErrorMessageText() {
        return getText(ERROR_MESSAGE);
    }

    /**
     * Returns true if the Retry button is visible.
     * Inherits isPresent() from BasePage.
     */
    public boolean isRetryButtonVisible() {
        return isPresent(RETRY_BUTTON);
    }

    /**
     * Taps the Retry button.
     * Inherits tap() from BasePage.
     */
    public void tapRetryButton() {
        tap(RETRY_BUTTON);
    }

    // ════════════════════════════════════════════════════════════
    // RESULTS PRESENCE CHECKS
    // ════════════════════════════════════════════════════════════

    /**
     * Returns true if day result cards are currently visible.
     * Inherits isVisible() from BasePage.
     */
    public boolean areResultsVisible() {
        return isVisible(DAY_CARD);
    }

    /**
     * Returns true if day result cards are NOT present on screen.
     * Used to verify previous city data was cleared (TC-11).
     * Inherits isAbsent() from BasePage.
     */
    public boolean areResultsAbsent() {
        return isAbsent(DAY_CARD);
    }
}
