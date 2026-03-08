package com.activityranking.framework.pages;

import com.activityranking.framework.utils.WaitUtils;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.List;

/**
 * ════════════════════════════════════════════════════════════════
 * SearchPage  –  Page Object for the City Search Screen
 * ════════════════════════════════════════════════════════════════
 *
 * Extends BasePage to inherit:
 *   • driver / wait fields
 *   • tap(), type(), getText(), isVisible(), isAbsent()
 *   • scrollDown(), swipe(), platformLocator()
 *
 * This page only contains:
 *   • Locators specific to the search screen
 *   • Actions specific to the search screen
 *   • State checks specific to the search screen
 *
 * Locator strategy:
 *   Accessibility IDs  →  preferred (cross-platform, survives refactors)
 *   UiAutomator2       →  Android fallback when AccessibilityId unavailable
 *   NSPredicate string →  iOS  fallback when AccessibilityId unavailable
 * ════════════════════════════════════════════════════════════════
 */
public class SearchPage extends BasePage {

    // ════════════════════════════════════════════════════════════
    // LOCATORS  –  all in one place, easy to maintain
    // ════════════════════════════════════════════════════════════

    // City text input field
    private static final By SEARCH_FIELD =
            AppiumBy.accessibilityId("city-search-field");

    // Clear (X) button inside the search field
    private static final By CLEAR_BUTTON =
            AppiumBy.accessibilityId("search-clear-button");

    // Entire autocomplete dropdown container
    private static final By AUTOCOMPLETE_LIST =
            AppiumBy.accessibilityId("autocomplete-suggestion-list");

    // Each individual row inside the dropdown
    private static final By AUTOCOMPLETE_ITEM =
            AppiumBy.accessibilityId("autocomplete-suggestion-item");

    // iOS predictive keyboard bar (shown above keys)
    private static final By IOS_PREDICTIVE_BAR =
            AppiumBy.iOSNsPredicateString(
                    "type == 'XCUIElementTypeOther' AND name == 'predictiveKeyboard'");

    // Validation message shown when empty field is submitted
    private static final By VALIDATION_MESSAGE =
            AppiumBy.accessibilityId("search-validation-message");

    // "City not found" message shown for unrecognised input
    private static final By CITY_NOT_FOUND_MESSAGE =
            AppiumBy.accessibilityId("city-not-found-message");

    // Offline / no-network error banner
    private static final By OFFLINE_ERROR_MESSAGE =
            AppiumBy.accessibilityId("offline-error-message");

    // ════════════════════════════════════════════════════════════
    // CONSTRUCTOR
    // ════════════════════════════════════════════════════════════

    /**
     * Calls super(driver) so BasePage initialises the shared
     * driver and WaitUtils references.
     */
    public SearchPage(AppiumDriver driver) {
        super(driver);
    }

    // ════════════════════════════════════════════════════════════
    // ACTIONS  –  what a user can do on this screen
    // ════════════════════════════════════════════════════════════

    /**
     * Taps the city search field to bring keyboard focus.
     * Inherits tap() from BasePage.
     */
    public void tapSearchField() {
        tap(SEARCH_FIELD);
    }

    /**
     * Types the given text into the search field.
     * sendKeys fires the autocomplete listener on each keystroke.
     * Inherits type() from BasePage.
     *
     * @param text partial or full city name to type
     */
    public void typeInSearchField(String text) {
        type(SEARCH_FIELD, text);
    }

    /**
     * Clears the search field.
     * Uses the clear (X) button if present; falls back to element.clear().
     * Short pause allows keyboard/dropdown animation to settle.
     */
    public void clearSearchField() {
        if (isPresent(CLEAR_BUTTON)) {
            tap(CLEAR_BUTTON);
        } else {
            driver.findElement(SEARCH_FIELD).clear();
        }
        wait.pause(Duration.ofMillis(300));
    }

    /**
     * Submits the search by sending the IME action key ("\n").
     * Works on both Android (Search action) and iOS (Go / Search).
     */
    public void submitSearch() {
        // "\n" triggers the keyboard Search/Done/Enter action on both platforms
        type(SEARCH_FIELD, "\n");
    }

    /**
     * Waits for the autocomplete dropdown then taps the suggestion
     * matching the given city name exactly.
     *
     * Async handling: waits up to MEDIUM (5 s) for the API-driven
     * suggestions to populate before looking for the target item.
     *
     * @param cityName exact suggestion text to tap
     */
    public void selectSuggestion(String cityName) {
        // Wait for dropdown to appear (network response is async)
        wait.waitForVisible(AUTOCOMPLETE_LIST, WaitUtils.MEDIUM);

        // Fluent wait for the specific suggestion to appear in the list
        WebElement target = wait.fluentWait(WaitUtils.MEDIUM)
                .until(d -> {
                    for (WebElement e : d.findElements(AUTOCOMPLETE_ITEM)) {
                        if (e.getText().equals(cityName)) {
                            return e;
                        }
                    }
                    return null;
                });

        target.click();
    }

    /**
     * Returns the current text inside the search field.
     * Inherits getText() from BasePage.
     */
    public String getSearchFieldText() {
        return getText(SEARCH_FIELD);
    }

    // ════════════════════════════════════════════════════════════
    // STATE CHECKS  –  what the tester can assert about this screen
    // ════════════════════════════════════════════════════════════

    /**
     * Returns true if the autocomplete dropdown is visible.
     * Inherits isVisible() from BasePage.
     */
    public boolean isAutocompleteVisible() {
        return isVisible(AUTOCOMPLETE_LIST);
    }

    /**
     * Returns true if the search input field is visible.
     * Useful to assert that the app is still on the search screen.
     */
    public boolean isSearchFieldVisible() {
        return isVisible(SEARCH_FIELD);
    }

    /**
     * Waits up to SHORT (2 s) for the dropdown to appear.
     * Used for TC-01 which requires suggestions within 2 seconds.
     *
     * @return true if visible within SHORT timeout
     */
    public boolean waitForAutocompleteVisible() {
        try {
            wait.waitForVisible(AUTOCOMPLETE_LIST, WaitUtils.SHORT);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns all visible suggestion texts as a List<String>.
     * Waits for the dropdown before collecting.
     */
    public List<String> getAutocompleteSuggestions() {
        wait.waitForVisible(AUTOCOMPLETE_LIST, WaitUtils.MEDIUM);
        // Inherits getAllText() from BasePage
        return getAllText(AUTOCOMPLETE_ITEM);
    }

    /**
     * Returns true if the autocomplete dropdown is NOT visible.
     * Inherits isAbsent() from BasePage.
     */
    public boolean isAutocompleteAbsent() {
        return isAbsent(AUTOCOMPLETE_LIST);
    }

    /**
     * Returns true if the iOS predictive keyboard bar is visible.
     * Inherits isVisible() from BasePage (iOS-only check).
     */
    public boolean isIOSPredictiveBarVisible() {
        return isVisible(IOS_PREDICTIVE_BAR);
    }

    /**
     * Returns true if the empty-field validation message is visible.
     * Inherits isPresent() from BasePage.
     */
    public boolean isValidationMessageVisible() {
        return isPresent(VALIDATION_MESSAGE);
    }

    /**
     * Returns true if the city-not-found message is visible.
     * Inherits isPresent() from BasePage.
     */
    public boolean isCityNotFoundMessageVisible() {
        return isPresent(CITY_NOT_FOUND_MESSAGE);
    }

    /**
     * Returns true if the offline error banner is visible.
     * Inherits isPresent() from BasePage.
     */
    public boolean isOfflineErrorVisible() {
        return isPresent(OFFLINE_ERROR_MESSAGE);
    }
}
