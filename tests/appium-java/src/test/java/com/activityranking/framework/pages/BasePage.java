package com.activityranking.framework.pages;

import com.activityranking.framework.utils.WaitUtils;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * ════════════════════════════════════════════════════════════════
 * BasePage – Foundation of the Page Object Model
 * ════════════════════════════════════════════════════════════════
 *
 * Every page class (SearchPage, ResultsPage, …) extends BasePage.
 *
 * WHY A BASE PAGE?
 *   Without BasePage, every page would duplicate:
 *     - driver field
 *     - WaitUtils instance
 *     - tap / scroll / getText helpers
 *   BasePage keeps those in one place. If WaitUtils changes,
 *   only BasePage needs updating — not every page class.
 *
 * WHAT IT PROVIDES:
 *   1. Protected driver + wait references for all child pages
 *   2. Common mobile actions: tap, scroll, getText, isVisible …
 *   3. Platform-aware helpers (Android vs iOS)
 *   4. Scroll utility using W3C Actions API (Appium 2.x standard)
 * ════════════════════════════════════════════════════════════════
 */
public abstract class BasePage {

    // ── Shared state (accessible by all child pages) ─────────────

    protected final AppiumDriver driver;
    protected final WaitUtils    wait;

    // ── Constructor ───────────────────────────────────────────────

    /**
     * Every child page calls super(driver) to initialise
     * the shared driver and WaitUtils instance.
     */
    protected BasePage(AppiumDriver driver) {
        this.driver = driver;
        this.wait   = new WaitUtils(driver);
    }

    // ════════════════════════════════════════════════════════════
    // COMMON ACTIONS
    // ════════════════════════════════════════════════════════════

    /**
     * Taps (clicks) an element after waiting for it to be clickable.
     * Use this instead of element.click() directly in page methods.
     *
     * @param locator By locator of the element to tap
     */
    protected void tap(By locator) {
        wait.waitForClickable(locator).click();
    }

    /**
     * Types text into a field after waiting for it to be visible.
     * Uses sendKeys so each keystroke fires the input listener.
     *
     * @param locator By locator of the input field
     * @param text    text to type
     */
    protected void type(By locator, String text) {
        wait.waitForVisible(locator).sendKeys(text);
    }

    /**
     * Clears a text field and types new text into it.
     *
     * @param locator By locator of the input field
     * @param text    replacement text
     */
    protected void clearAndType(By locator, String text) {
        WebElement field = wait.waitForVisible(locator);
        field.clear();
        field.sendKeys(text);
    }

    /**
     * Returns the visible text of an element.
     *
     * @param locator By locator of the element
     * @return text content as a String
     */
    protected String getText(By locator) {
        return wait.waitForVisible(locator).getText();
    }

    /**
     * Returns all matching elements' text as a List<String>.
     *
     * @param locator By locator for multiple elements
     * @return list of text values
     */
    protected List<String> getAllText(By locator) {
        List<String> texts = new ArrayList<>();
        for (WebElement el : driver.findElements(locator)) {
            texts.add(el.getText());
        }
        return texts;
    }

    /**
     * Returns true if the element located by the given locator is
     * currently present in the DOM (visible or not).
     *
     * @param locator By locator to check
     * @return true if present
     */
    protected boolean isPresent(By locator) {
        return wait.isPresent(locator);
    }

    /**
     * Returns true if the element is visible on screen right now.
     * Uses a SHORT wait to avoid slow test failures.
     *
     * @param locator By locator to check
     * @return true if visible
     */
    protected boolean isVisible(By locator) {
        try {
            wait.waitForVisible(locator, WaitUtils.SHORT);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns true if the element is NOT visible after waiting the
     * given duration. Used for "should NOT be present" assertions.
     *
     * @param locator By locator to check
     * @return true if absent
     */
    protected boolean isAbsent(By locator) {
        return wait.assertAbsent(locator, WaitUtils.SHORT);
    }

    // ════════════════════════════════════════════════════════════
    // SCROLL UTILITIES  (W3C Actions API – Appium 2.x)
    // ════════════════════════════════════════════════════════════

    /**
     * Scrolls the screen downward by a fixed amount.
     * Uses the W3C Pointer Actions API supported by Appium 2.x.
     * (Replaces the deprecated TouchAction from Appium 1.x)
     */
    protected void scrollDown() {
        Dimension size   = driver.manage().window().getSize();
        int       startY = (int) (size.height * 0.70);
        int       endY   = (int) (size.height * 0.30);
        int       x      = size.width / 2;
        swipe(x, startY, x, endY);
    }

    /**
     * Scrolls the screen upward by a fixed amount.
     */
    protected void scrollUp() {
        Dimension size   = driver.manage().window().getSize();
        int       startY = (int) (size.height * 0.30);
        int       endY   = (int) (size.height * 0.70);
        int       x      = size.width / 2;
        swipe(x, startY, x, endY);
    }

    /**
     * Performs a swipe gesture from (startX, startY) to (endX, endY)
     * using the W3C PointerInput Actions API.
     *
     * This replaces the deprecated TouchAction / MultiTouchAction
     * from Appium 1.x and works on both Android and iOS with Appium 2.x.
     *
     * @param startX  starting X coordinate
     * @param startY  starting Y coordinate
     * @param endX    ending X coordinate
     * @param endY    ending Y coordinate
     */
    protected void swipe(int startX, int startY, int endX, int endY) {
        // Create a finger pointer input
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");

        Sequence swipeSequence = new Sequence(finger, 1)
                // Move finger to start point
                .addAction(finger.createPointerMove(
                        Duration.ZERO,
                        PointerInput.Origin.viewport(),
                        startX, startY))
                // Press down
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                // Slow move to end point (500ms – mimics a real swipe)
                .addAction(finger.createPointerMove(
                        Duration.ofMillis(500),
                        PointerInput.Origin.viewport(),
                        endX, endY))
                // Release finger
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(List.of(swipeSequence));
    }

    /**
     * Scrolls down repeatedly until an element with the given locator
     * becomes visible on screen (max 10 scrolls).
     *
     * @param locator By locator of the element to scroll to
     */
    protected void scrollToElement(By locator) {
        int maxScrolls = 10;
        for (int i = 0; i < maxScrolls; i++) {
            if (isVisible(locator)) return;
            scrollDown();
            wait.pause(Duration.ofMillis(300));
        }
    }

    // ════════════════════════════════════════════════════════════
    // PLATFORM HELPERS
    // ════════════════════════════════════════════════════════════

    /**
     * Returns true if the current platform is Android.
     * Used in pages that need platform-specific behaviour.
     */
    protected boolean isAndroid() {
        return driver.getCapabilities()
                .getPlatformName()
                .toString()
                .equalsIgnoreCase("android");
    }

    /**
     * Returns true if the current platform is iOS.
     */
    protected boolean isIOS() {
        return driver.getCapabilities()
                .getPlatformName()
                .toString()
                .equalsIgnoreCase("ios");
    }

    /**
     * Returns the platform-appropriate locator from the two given options.
     * Keeps page methods clean when a locator differs between platforms.
     *
     * @param androidLocator locator to use on Android
     * @param iosLocator     locator to use on iOS
     * @return the correct locator for the current platform
     */
    protected By platformLocator(By androidLocator, By iosLocator) {
        return isAndroid() ? androidLocator : iosLocator;
    }

    // ════════════════════════════════════════════════════════════
    // NAVIGATION
    // ════════════════════════════════════════════════════════════

    /**
     * Presses the native device Back button.
     * On Android this is the hardware/soft back key.
     * On iOS this navigates to the previous screen via XCUITest.
     */
    protected void goBack() {
        driver.navigate().back();
    }

    /**
     * Hides the on-screen keyboard if it is currently visible.
     */
    protected void hideKeyboard() {
        try {
            driver.hideKeyboard();
        } catch (Exception ignored) {
            // Keyboard may already be hidden; safe to ignore
        }
    }
}
