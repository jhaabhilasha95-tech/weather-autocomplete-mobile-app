package com.activityranking.framework.utils;

import com.activityranking.framework.config.ConfigLoader;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * WaitUtils – centralised explicit and fluent wait helpers.
 *
 * Why explicit waits matter on mobile:
 *   • Network responses (autocomplete, ranking API) are async.
 *   • Animations and keyboard appearances change the DOM dynamically.
 *   • Implicit waits are too blunt; explicit waits target specific conditions.
 *
 * Timeouts are driven by config.json (explicitShortSeconds, etc.) so
 * they can be adjusted per environment without recompiling.
 */
public class WaitUtils {

    // ── Timeout constants – sourced from config.json ─────────────
    public static final Duration SHORT  = ConfigLoader.timeouts().explicitShort;
    public static final Duration MEDIUM = ConfigLoader.timeouts().explicitMedium;
    public static final Duration LONG   = ConfigLoader.timeouts().explicitLong;

    // Poll interval for fluent waits
    private static final Duration POLL = Duration.ofMillis(300);

    private final AppiumDriver driver;

    public WaitUtils(AppiumDriver driver) {
        this.driver = driver;
    }

    // ── Visibility waits ─────────────────────────────────────────

    /**
     * Waits until the element located by the given locator is visible.
     *
     * @param locator  By locator for the target element
     * @param timeout  maximum time to wait
     * @return the visible WebElement
     */
    public WebElement waitForVisible(By locator, Duration timeout) {
        return new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Convenience overload using MEDIUM timeout. */
    public WebElement waitForVisible(By locator) {
        return waitForVisible(locator, MEDIUM);
    }

    // ── Invisibility waits ────────────────────────────────────────

    /**
     * Waits until the element is no longer visible (e.g., loading spinner gone).
     *
     * @param locator  By locator for the element that should disappear
     * @param timeout  maximum time to wait
     */
    public void waitForInvisible(By locator, Duration timeout) {
        new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /** Convenience overload using MEDIUM timeout. */
    public void waitForInvisible(By locator) {
        waitForInvisible(locator, MEDIUM);
    }

    // ── Clickability waits ────────────────────────────────────────

    /**
     * Waits until the element is present and clickable.
     * Use before tapping any button or list item.
     */
    public WebElement waitForClickable(By locator, Duration timeout) {
        return new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.elementToBeClickable(locator));
    }

    public WebElement waitForClickable(By locator) {
        return waitForClickable(locator, MEDIUM);
    }

    // ── Text waits ────────────────────────────────────────────────

    /**
     * Waits until at least one element matching the locator contains the
     * expected text. Useful for asserting city header or activity names.
     */
    public WebElement waitForTextPresent(By locator, String expectedText, Duration timeout) {
        return new WebDriverWait(driver, timeout)
                .until(driver -> {
                    for (WebElement e : driver.findElements(locator)) {
                        if (e.getText().contains(expectedText)) {
                            return e;
                        }
                    }
                    return null;
                });
    }

    public WebElement waitForTextPresent(By locator, String expectedText) {
        return waitForTextPresent(locator, expectedText, MEDIUM);
    }

    // ── List size waits ───────────────────────────────────────────

    /**
     * Waits until the number of elements matching the locator reaches
     * the expected minimum count. Used for asserting 7 day cards loaded.
     */
    public List<WebElement> waitForMinimumElements(By locator, int minCount, Duration timeout) {
        return new WebDriverWait(driver, timeout)
                .until(driver -> {
                    List<WebElement> found = driver.findElements(locator);
                    return found.size() >= minCount ? found : null;
                });
    }

    public List<WebElement> waitForMinimumElements(By locator, int minCount) {
        return waitForMinimumElements(locator, minCount, MEDIUM);
    }

    // ── Fluent wait (with custom ignore) ─────────────────────────

    /**
     * Returns a FluentWait instance pre-configured with polling interval
     * and NoSuchElementException suppression.
     * Use when conditions are complex and need custom polling logic.
     */
    public FluentWait<AppiumDriver> fluentWait(Duration timeout) {
        return new FluentWait<>(driver)
                .withTimeout(timeout)
                .pollingEvery(POLL)
                .ignoring(NoSuchElementException.class);
    }

    // ── Presence check (non-throwing) ────────────────────────────

    /**
     * Returns true if an element is present in the DOM right now,
     * without throwing an exception. Useful for asserting absence.
     */
    public boolean isPresent(By locator) {
        // Temporarily disable implicit wait to make this check instant
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        try {
            return !driver.findElements(locator).isEmpty();
        } finally {
            // Restore the global implicit wait
            driver.manage().timeouts().implicitlyWait(
                    ConfigLoader.timeouts().implicitWait
            );
        }
    }

    /**
     * Waits up to the given timeout and asserts that the element does NOT appear.
     * Returns true if the element remains absent for the full duration.
     */
    public boolean assertAbsent(By locator, Duration timeout) {
        try {
            new WebDriverWait(driver, timeout)
                    .until(ExpectedConditions.visibilityOfElementLocated(locator));
            return false; // element appeared – assertion should fail
        } catch (TimeoutException e) {
            return true;  // element never appeared – as expected
        }
    }

    // ── Fixed pause (use sparingly) ───────────────────────────────

    /**
     * Thread.sleep wrapper. Only use when no condition-based wait is applicable
     * (e.g., waiting for a keyboard animation to fully settle).
     */
    public void pause(Duration duration) {
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
