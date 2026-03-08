# Activity Ranking – Mobile Test Automation Framework

> End-to-end BDD test suite for the **Activity Ranking** mobile application.  
> Covers city-search autocomplete, 7-day weather-based activity ranking, API
> integration, negative paths, and edge cases — on **Android** and **iOS**.

---

## Table of Contents

1. [Overview](#overview)
2. [Technology Stack](#technology-stack)
3. [Architecture](#architecture)
4. [Project Structure](#project-structure)
5. [Prerequisites](#prerequisites)
6. [Installation & Setup](#installation--setup)
7. [Configuration](#configuration)
8. [Running the Tests](#running-the-tests)
9. [Test Coverage](#test-coverage)
10. [Reports](#reports)
11. [Framework Design Decisions](#framework-design-decisions)
12. [App Accessibility ID Contract](#app-accessibility-id-contract)
13. [Known Limitations & Assumptions](#known-limitations--assumptions)
14. [Contributing – Adding New Tests](#contributing--adding-new-tests)
15. [CI / CD Integration](#ci--cd-integration)
16. [Troubleshooting](#troubleshooting)

---

## Overview

This repository contains the complete test automation suite for the **Activity
Ranking** mobile feature, which integrates city-based weather forecasts from
the [Open-Meteo API](https://open-meteo.com/) to rank four activities
(Skiing, Surfing, Outdoor Sightseeing, Indoor Sightseeing) for the next 7 days.

The suite is structured as a three-layer deliverable:

| Layer | Artefact | Location |
|---|---|---|
| **BDD Criteria** | Gherkin feature file (43 scenarios) | `tests/appium-java/src/test/resources/features/activity_ranking.feature` |
| **Automated Tests** | Appium 2.x + Cucumber + TestNG | `tests/appium-java/` |
| **Manual Script** | Step-by-step exploratory guide | `manual-test-script.md` |

---

## Technology Stack

| Concern | Technology | Version |
|---|---|---|
| Language | Java | 11 |
| Mobile automation | Appium Java Client | 9.1.0 |
| WebDriver core | Selenium | 4.18.1 |
| BDD framework | Cucumber | 7.15.0 |
| Test runner | TestNG | 7.9.0 |
| Assertions | AssertJ | 3.25.3 |
| JSON configuration | Jackson Databind | 2.17.1 |
| DI (step defs) | Cucumber PicoContainer | 7.15.0 |
| Build tool | Maven | 3.x |
| Android driver | UiAutomator2 | via Appium 2.x |
| iOS driver | XCUITest | via Appium 2.x |

---

## Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                        TEST EXECUTION LAYER                         │
│  TestNG (testng.xml)  →  TestRunner  →  Cucumber Scenarios          │
└───────────────────────────────┬─────────────────────────────────────┘
                                │ Cucumber glue
┌───────────────────────────────▼─────────────────────────────────────┐
│                        STEP DEFINITION LAYER                        │
│                                                                     │
│  CommonSteps          AutocompleteSteps     SelectionSteps          │
│  (Background)         (TC-01 – TC-07)       (TC-08 – TC-11)         │
│                                                                     │
│  ResultsSteps         NegativeAndEdgeSteps                          │
│  (TC-12 – TC-22)      (TC-23 – TC-31, TC-EC-01 – TC-EC-10)          │
│                                                                     │
│  ── Shared state flows via PicoContainer-injected TestContext ──    │
└───────────────────────────────┬─────────────────────────────────────┘
                                │ calls
┌───────────────────────────────▼─────────────────────────────────────┐
│                         PAGE OBJECT LAYER                           │
│                                                                     │
│       BasePage  ◄──────  SearchPage                                 │
│      (shared)   ◄──────  ResultsPage                                │
│                                                                     │
│  All locators use AccessibilityId (cross-platform primary)          │
│  Scroll / swipe use W3C Actions API (Appium 2.x standard)           │
└───────────────────────────────┬─────────────────────────────────────┘
                                │ uses
┌───────────────────────────────▼─────────────────────────────────────┐
│                      INFRASTRUCTURE LAYER                           │
│                                                                     │
│  DriverManager (ThreadLocal)    WaitUtils (explicit waits)          │
│  DriverConfig  (factory)        ConfigLoader (config.json / -D)     │
│  Hooks         (@Before / @After lifecycle)                         │
└─────────────────────────────────────────────────────────────────────┘
                                │ reads
┌───────────────────────────────▼─────────────────────────────────────┐
│  src/test/resources/config.json   (device caps, timeouts, server)   │
│  System properties  -DplatformName=  -Dandroid.device=  etc.        │
└─────────────────────────────────────────────────────────────────────┘
```

### Driver Lifecycle (per scenario)

```
PicoContainer builds object graph
         │
         ▼
Hooks @Before  →  DriverConfig.createDriver()
                         │
                         ▼
               DriverManager.setDriver()   ← ThreadLocal slot
                         │
                         ▼
            TestContext.setDriver()        ← invalidates page-object cache
                         │
                         ▼
         Gherkin steps execute
         (page objects created lazily on first access)
                         │
                         ▼
Hooks @After   →  screenshot on failure
               →  driver.quit()
               →  DriverManager.removeDriver()  ← cleans ThreadLocal
```

---

## Project Structure

```
assignment/
│
├── manual-test-script.md                 # Manual exploratory test script
│
└── tests/
    └── appium-java/
        ├── pom.xml                       # Maven build & dependency management
        ├── testng.xml                    # TestNG suite configuration
        │
        └── src/test/
            ├── resources/
            │   ├── config.json           # All device / server / timeout config
            │   └── features/
            │       └── activity_ranking.feature   # Feature file on classpath
            │
            └── java/com/activityranking/framework/
                │
                ├── config/
                │   ├── ConfigLoader.java     # JSON + system-property config reader
                │   └── DriverConfig.java     # Appium driver factory (Android / iOS)
                │
                ├── driver/
                │   └── DriverManager.java    # ThreadLocal driver registry
                │
                ├── context/
                │   └── TestContext.java      # Scenario-scoped shared state (PicoContainer)
                │
                ├── hooks/
                │   └── Hooks.java            # @Before / @After lifecycle + screenshots
                │
                ├── pages/
                │   ├── BasePage.java         # Common actions, scroll (W3C API), platform helpers
                │   ├── SearchPage.java       # City search screen page object
                │   └── ResultsPage.java      # 7-day ranking results screen page object
                │
                ├── utils/
                │   └── WaitUtils.java        # Explicit / fluent waits, presence checks
                │
                ├── stepdefs/
                │   ├── CommonSteps.java          # Background precondition steps
                │   ├── AutocompleteSteps.java    # TC-01 – TC-07  (autocomplete)
                │   ├── SelectionSteps.java       # TC-08 – TC-11  (city selection)
                │   ├── ResultsSteps.java         # TC-12 – TC-22  (results + UI)
                │   └── NegativeAndEdgeSteps.java # TC-23 – TC-31, TC-EC-01–10
                │
                └── runners/
                    └── TestRunner.java           # AbstractTestNGCucumberTests entry point
```

---

## Prerequisites

| Requirement | Minimum version | Notes |
|---|---|---|
| Java JDK | 11 | `JAVA_HOME` must be set |
| Apache Maven | 3.8+ | `mvn -v` to verify |
| Node.js | 18+ | Required by Appium |
| Appium Server | 2.x | `npm install -g appium` |
| Android SDK | API 31+ | For Android tests; set `ANDROID_HOME` |
| Xcode | 14+ | For iOS tests (macOS only) |
| Android Emulator / Device | API 31+ | Or physical device via USB |
| iOS Simulator / Device | iOS 16+ | Or physical device (requires signing) |

### Environment Variables

Set these before running any commands. Add them to your shell profile
(`~/.zshrc`, `~/.bashrc`, or `~/.bash_profile`) to make them permanent.

```bash
# Java (required)
export JAVA_HOME=$(/usr/libexec/java_home -v 11)   # macOS
# export JAVA_HOME=/usr/lib/jvm/java-11-openjdk     # Linux

# Android SDK (required for Android tests)
export ANDROID_HOME=$HOME/Library/Android/sdk       # macOS
# export ANDROID_HOME=$HOME/Android/Sdk             # Linux
export PATH=$PATH:$ANDROID_HOME/emulator
export PATH=$PATH:$ANDROID_HOME/platform-tools
export PATH=$PATH:$ANDROID_HOME/tools

# Apply changes in current terminal session
source ~/.zshrc   # or source ~/.bashrc

# Verify
java -version         # should print: openjdk 11.x.x
echo $ANDROID_HOME    # should print the SDK path
adb version           # should print Android Debug Bridge version
```

### Install Appium & drivers

```bash
# Install Appium 2.x globally
npm install -g appium

# Install the Android driver (UiAutomator2)
appium driver install uiautomator2

# Install the iOS driver (XCUITest)
appium driver install xcuitest

# Verify installation
appium driver list --installed
```

---

## Installation & Setup

```bash
# 1. Clone the repository
git clone https://github.com/your-org/activity-ranking-tests.git
cd activity-ranking-tests

# 2. Install Maven dependencies
cd tests/appium-java
mvn clean install -DskipTests

# 3. Edit config.json with your device details
#    (see Configuration section below)
vi src/test/resources/config.json

# 4. Start the Appium server
appium --port 4723

# 5. Start your Android emulator or connect a device
#    Android: emulator -avd Pixel_6_API_34
#    iOS:     open Xcode → Simulator
```

> **Feature file location**  
> The single canonical feature file lives at
> `tests/appium-java/src/test/resources/features/activity_ranking.feature`.
> Maven places `src/test/resources/` on the test classpath, so `TestRunner`
> reads it directly at runtime — one file, zero sync risk.

---

## Configuration

All configuration lives in one place:
`tests/appium-java/src/test/resources/config.json`

```json
{
  "platformName": "android",
  "appiumServer": "http://127.0.0.1:4723",

  "timeouts": {
    "implicitWaitSeconds": 5,
    "newCommandTimeoutSeconds": 120,
    "explicitShortSeconds": 2,
    "explicitMediumSeconds": 5,
    "explicitLongSeconds": 30
  },

  "android": {
    "deviceName": "emulator-5554",
    "platformVersion": "14",
    "appPath": "/path/to/ActivityRanking.apk",
    "automationName": "UiAutomator2",
    "appPackage": "com.activityranking.app",
    "appActivity": "com.activityranking.app.MainActivity"
  },

  "ios": {
    "deviceName": "iPhone 15 Pro",
    "platformVersion": "17.4",
    "appPath": "/path/to/ActivityRanking.app",
    "automationName": "XCUITest",
    "bundleId": "com.activityranking.app"
  }
}
```

### Configuration Priority (highest → lowest)

```
CLI / CI system property  -DplatformName=ios       ← always wins
       ↓
config.json value         "platformName": "android" ← default
```

Every config value can be overridden at runtime with a `-D` flag — no
recompilation needed.

| System property | Example | Overrides |
|---|---|---|
| `platformName` | `-DplatformName=ios` | `config.json → platformName` |
| `appium.server` | `-Dappium.server=http://192.168.1.10:4723` | `config.json → appiumServer` |
| `android.device` | `-Dandroid.device=emulator-5556` | `config.json → android.deviceName` |
| `android.version` | `-Dandroid.version=13` | `config.json → android.platformVersion` |
| `android.app` | `-Dandroid.app=/builds/app.apk` | `config.json → android.appPath` |
| `ios.device` | `-Dios.device=iPhone 14` | `config.json → ios.deviceName` |
| `ios.version` | `-Dios.version=16.4` | `config.json → ios.platformVersion` |
| `ios.app` | `-Dios.app=/builds/App.app` | `config.json → ios.appPath` |
| `app.bundleId` | `-Dapp.bundleId=com.myorg.app` | Bundle ID used to re-activate app after backgrounding (TC-EC-03). Defaults to `com.activityranking.app`. |

---

## Running the Tests

### Run all tests (Android)

```bash
cd tests/appium-java
mvn test -DplatformName=android
```

### Run all tests (iOS)

```bash
mvn test -DplatformName=ios
```

### Run a single test case by tag

```bash
mvn test -DplatformName=android -Dcucumber.filter.tags="@TC-01"
```

### Run a feature section

```bash
# All autocomplete tests
mvn test -DplatformName=android -Dcucumber.filter.tags="@autocomplete"

# All results-display tests
mvn test -DplatformName=android -Dcucumber.filter.tags="@results"

# All negative scenarios
mvn test -DplatformName=android -Dcucumber.filter.tags="@negative"

# All edge cases
mvn test -DplatformName=android -Dcucumber.filter.tags="@edge"
```

### Run platform-specific scenarios only

```bash
# Android-only tests (e.g., Android keyboard, font size)
mvn test -DplatformName=android -Dcucumber.filter.tags="@android"

# iOS-only tests (e.g., Dynamic Type, predictive keyboard)
mvn test -DplatformName=ios -Dcucumber.filter.tags="@ios"
```

### Run against a remote Appium server (device farm / CI)

```bash
mvn test \
  -DplatformName=android \
  -Dappium.server=http://ci-device-farm:4723 \
  -Dandroid.device=emulator-5556 \
  -Dandroid.app=/builds/latest/ActivityRanking.apk
```

### Enable parallel execution

Edit `tests/appium-java/testng.xml`:

```xml
<suite name="Activity Ranking – Appium TestNG Suite"
       parallel="methods"
       thread-count="4">
```

And in `TestRunner.java` set `@DataProvider(parallel = true)`.  
Each scenario receives its own isolated driver via `DriverManager`'s `ThreadLocal`.

---

## Test Coverage

### Scenario Tags

| Tag | Scope | Count |
|---|---|---|
| `@autocomplete` | Autocomplete behaviour (TC-01 – TC-07) | 7 |
| `@selection` | City selection & ranking trigger (TC-08 – TC-11) | 4 |
| `@results` | 7-day result structure & validation (TC-12 – TC-17) | 7 (includes 1 Scenario Outline × 3 rows) |
| `@api` | Open-Meteo API integration verification (TC-18) | 1 |
| `@ui` | Mobile UI & interaction (TC-19 – TC-22) | 4 |
| `@loading` | Loading & async states (TC-23 – TC-24) | 2 |
| `@negative` | Negative scenarios (TC-25 – TC-31) | 7 |
| `@edge` | Edge cases (TC-EC-01 – TC-EC-10) | 11 |
| `@android` | Android-specific scenarios | subset |
| `@ios` | iOS-specific scenarios | subset |

**Total: 43 scenario blocks (42 Scenarios + 1 Scenario Outline × 3 examples) = 45 test executions**

### Coverage Matrix

| Area | What is tested |
|---|---|
| Autocomplete trigger | Minimum 3-character threshold, 2-second response SLA |
| Suggestion accuracy | Exact match, multi-match, special characters, diacritics, emoji |
| Keyboard interaction | iOS predictive bar independence, Android keyboard obscuration |
| City selection | Tap-to-select, keyboard submit, city header, result replacement |
| Result structure | Exactly 7 days, all fields present (date / activity / rank / reasoning) |
| Rank validation | All values 1–10 inclusive |
| Activity coverage | All 4 activities ranked each day |
| Reasoning content | Non-empty, weather-keyword reference |
| Date accuracy | Starts tomorrow, 7 consecutive, no duplicates, timezone correctness |
| Climate correctness | Rank ordering reflects real-world climate (Aspen / Honolulu / Reykjavik) |
| API verification | HTTPS call to `api.open-meteo.com`, lat/lon/range parameters |
| Mobile UI | Scroll all 7 cards, rotation preserves results, font scale support |
| Error states | Offline banner, API failure + Retry button, Retry re-fetches |
| Empty / invalid input | Empty submit blocked, unrecognised city → not-found message |
| Edge inputs | 200+ chars, numeric-only, emoji, rapid type/backspace, debounce |
| App lifecycle | Background/resume during load, background/resume with results |
| Network resilience | Wi-Fi→cellular handover, 2G throttle, double-tap deduplication |
| Duplicate city names | Springfield disambiguation (country/state suffix) |
| Memory pressure | Results load under low-memory conditions |

---

## Reports

After a test run, reports are generated under `tests/appium-java/target/cucumber-reports/`:

| Report | Path | Purpose |
|---|---|---|
| **HTML** | `target/cucumber-reports/report.html` | Human-readable results with scenario steps |
| **JSON** | `target/cucumber-reports/report.json` | Machine-readable; consumed by Allure / Jenkins |
| **TestNG XML** | `target/cucumber-reports/testng-report.xml` | TestNG-native XML for CI dashboards |

### Generating an Allure Report (optional)

```bash
# Install Allure CLI (macOS)
brew install allure

# Run tests (JSON report is auto-generated)
mvn test -DplatformName=android

# Generate and open Allure report
allure generate target/cucumber-reports --clean -o target/allure-report
allure open target/allure-report
```

### Screenshot on Failure

`Hooks.java` automatically captures a PNG screenshot on every failed scenario
and attaches it inline to the Cucumber HTML / JSON report. No extra tooling needed.

---

## Framework Design Decisions

### 1. Page Object Model (POM) with `BasePage`

All screen interactions are encapsulated in `SearchPage` and `ResultsPage`, both
extending `BasePage`. `BasePage` centralises:
- `tap()`, `type()`, `getText()`, `isVisible()`, `isAbsent()` helpers
- Scroll / swipe via the **W3C Actions API** (replaces deprecated Appium 1.x `TouchAction`)
- Platform detection (`isAndroid()` / `isIOS()`)

### 2. Singleton-per-Scenario Driver via `DriverManager` (ThreadLocal)

`DriverManager` wraps an `InheritableThreadLocal<AppiumDriver>`. This means:
- **Sequential runs**: one thread, one driver
- **Parallel runs**: each thread holds its own isolated driver — no shared state, no race conditions

### 3. Dependency Injection via Cucumber PicoContainer

Step-definition classes receive a `TestContext` via constructor injection. PicoContainer
constructs the object graph **before** `@Before` runs, so page objects must never be created
in constructors. All page-object access is deferred to lazy accessor methods:

```java
// WRONG – driver is null at construction time
public MySteps(TestContext ctx) {
    this.page = ctx.getSearchPage();   // NullPointerException!
}

// CORRECT – lazy accessor, called only inside step methods
private SearchPage searchPage() {
    return context.getSearchPage();    // driver is live here
}
```

### 4. Configuration Priority: CLI flag > config.json

`ConfigLoader` reads `config.json` once at class-load time and returns JVM system
properties with priority over JSON values. This means CI pipelines can override any
value with `-D` flags without touching source files.

### 5. Explicit Waits over Implicit Waits

All synchronisation uses `WaitUtils` (backed by `WebDriverWait` and `FluentWait`)
rather than implicit waits. Implicit waits interact badly with `isPresent()` checks,
causing slow false-negatives. `WaitUtils.isPresent()` temporarily disables the
implicit wait for instant DOM queries, then restores it.

### 6. Java 11 Compatibility

The entire codebase targets Java 11. No Java 14+ switch expressions, no Java 16+
`Stream.toList()`. All collection building uses `for` loops with `ArrayList`, and
switch statements use traditional `case x: break;` syntax.

---

## App Accessibility ID Contract

The framework locates every UI element by **Accessibility ID** — the
cross-platform identifier set by the app developers. The following IDs
**must** be present in the app build for all tests to run correctly.
If any ID changes, update the corresponding locator constant in the
relevant Page Object class.

### Search Screen (`SearchPage.java`)

| Accessibility ID | Element | Used in |
|---|---|---|
| `city-search-field` | City name text input | TC-01 – TC-31, all EC |
| `search-clear-button` | Clear (×) button inside search field | TC-04 |
| `autocomplete-suggestion-list` | Dropdown container | TC-01 – TC-07, TC-23, TC-31 |
| `autocomplete-suggestion-item` | Each row in the dropdown | TC-01 – TC-07, TC-EC-06 |
| `search-validation-message` | Empty-field validation prompt | TC-29 |
| `city-not-found-message` | Unrecognised city error | TC-28, TC-EC-01, TC-EC-02 |
| `offline-error-message` | No-network error banner | TC-25 |

### Results Screen (`ResultsPage.java`)

| Accessibility ID | Element | Used in |
|---|---|---|
| `loading-indicator` | Spinner / skeleton shown while fetching | TC-08, TC-23, TC-24 |
| `selected-city-header` | City name label above results | TC-10, TC-11, TC-EC-04 |
| `day-result-card` | One card per forecast day | TC-12, TC-19 |
| `day-date-label` | Date text inside each card | TC-12b, TC-16 |
| `activity-name-label` | Activity name inside each card | TC-12b, TC-14 |
| `activity-rank-label` | Numeric rank inside each card | TC-12b, TC-13 |
| `activity-reasoning-label` | Reasoning text inside each card | TC-12b, TC-15 |
| `error-message` | API / server error message | TC-26, TC-27 |
| `retry-button` | Retry CTA after API failure | TC-26, TC-27 |

> **iOS-only locator (NSPredicate)**  
> `type == 'XCUIElementTypeOther' AND name == 'predictiveKeyboard'`  
> Used in TC-06 to verify iOS predictive keyboard bar visibility.

---

## Known Limitations & Assumptions

Some test scenarios document behaviour that requires conditions that cannot be
set up entirely through Appium. The table below records what each scenario
assumes and how to satisfy it in practice.

| Scenario | Limitation / Assumption | How to handle |
|---|---|---|
| **TC-06** (iOS predictive keyboard) | iOS predictive keyboard must be ON in device settings | Pre-configure the simulator snapshot or use an MDM profile |
| **TC-18** (API verification) | Full request inspection needs a proxy tool | Run [BrowserMob Proxy](https://github.com/lightbody/browsermob-proxy) or [mitmproxy](https://mitmproxy.org/) alongside the test run |
| **TC-24** (2G throttle) | Network throttling must be configured externally | Use Android emulator network profiles (`emulator -netspeed gsm`) or macOS Network Link Conditioner |
| **TC-25** (offline) | Wi-Fi and cellular must both be disabled | Configure the emulator before the test; physical devices require manual toggle |
| **TC-26 / TC-27** (API failure / restore) | `api.open-meteo.com` must be blocked then unblocked | Use a proxy or `/etc/hosts` entry; the test asserts the app's response, not the block itself |
| **TC-EC-03 / TC-EC-04** (background / resume) | App bundle ID must match the running app | Pass `-Dapp.bundleId=com.yourorg.app` if bundle ID differs from the default |
| **TC-EC-05** (Wi-Fi → cellular) | Wi-Fi must be disabled mid-test | Requires physical device; emulator Wi-Fi/cellular distinction is not reliable |
| **TC-EC-08** (locale / timezone) | Device locale and timezone must be pre-set | Pre-configure the simulator/emulator before the run; cannot be changed programmatically mid-scenario |
| **TC-EC-09** (low memory) | Other heavy apps must be running | Pre-launch memory-intensive apps; emulator memory can be capped via AVD settings |
| **iOS real-device tests** | WebDriverAgent (WDA) must be signed and installed | Build WDA with your team's provisioning profile via Xcode; set `useNewWDA: false` after first install |
| **Assertion granularity** | Rank ordering (TC-17) and date format (TC-16) are loosely asserted | Exact assertions require knowing the app's locale and date-format contract; tighten once confirmed |

---

## Contributing – Adding New Tests

Follow these steps to add a scenario to the suite without breaking existing tests.

### Step 1 — Write the Gherkin scenario

Add the new scenario to the feature file:
`tests/appium-java/src/test/resources/features/activity_ranking.feature`

Tag it appropriately. Use existing tags where possible:

```gherkin
@TC-32 @autocomplete @android @ios
Scenario: My new scenario
  Given the user has selected "Paris" and results are displayed
  When  ...
  Then  ...
```

### Step 2 — Identify which step-def class owns the new steps

| New steps relate to... | Add to class |
|---|---|
| Background / shared preconditions | `CommonSteps.java` |
| Autocomplete / search field | `AutocompleteSteps.java` |
| City selection, loading trigger | `SelectionSteps.java` |
| Results display, dates, ranks, UI | `ResultsSteps.java` |
| Negative paths, error states, edge cases | `NegativeAndEdgeSteps.java` |

### Step 3 — Implement the step definition

```java
// Use a lazy accessor — never reference the driver in the constructor
@When("the user does something new")
public void userDoesNewThing() {
    searchPage().someNewAction();
}
```

### Step 4 — Add page methods if needed

If the new step interacts with a screen element not yet covered:

1. Add the `AccessibilityId` locator constant to the appropriate Page Object.
2. Add a method that wraps the action (`tap`, `type`, `isVisible`, etc.).
3. Use `BasePage` helpers (`tap()`, `getText()`, `isPresent()`) — never call
   driver methods directly from a step definition.

### Step 5 — Verify with dry-run before running on device

```bash
cd tests/appium-java
mvn test -DplatformName=android \
  -Dcucumber.filter.tags="@TC-32" \
  -Dcucumber.options="--dry-run"
```

A clean dry-run (exit code 0, no undefined steps) means your step text
matches correctly and you can proceed to run on a real device.

### Naming Conventions

| Item | Convention | Example |
|---|---|---|
| Scenario tags | `@TC-NN` + section tag | `@TC-32 @autocomplete` |
| Step-def methods | `camelCase`, verb-first | `userTapsSearchField()` |
| Page locator constants | `UPPER_SNAKE_CASE`, `private static final` | `AUTOCOMPLETE_LIST` |
| Page action methods | `camelCase`, descriptive | `selectSuggestion(String city)` |
| Page state-check methods | `isXxx()` / `areXxx()` for boolean | `isAutocompleteVisible()` |

---

## CI / CD Integration

### GitHub Actions example

```yaml
name: Appium Android Tests

on:
  push:
    branches: [ main, develop ]
  pull_request:

jobs:
  test:
    runs-on: ubuntu-latest

    steps:
      - uses: actions/checkout@v4

      - name: Set up JDK 11
        uses: actions/setup-java@v4
        with:
          java-version: '11'
          distribution: 'temurin'

      - name: Set up Node.js & Appium
        run: |
          npm install -g appium
          appium driver install uiautomator2

      - name: Start Android emulator
        uses: reactivecircus/android-emulator-runner@v2
        with:
          api-level: 34
          script: |
            appium --port 4723 &
            sleep 5
            cd tests/appium-java
            mvn test \
              -DplatformName=android \
              -Dandroid.device=emulator-5554 \
              -Dandroid.app=${{ secrets.APP_PATH }}

      - name: Upload test reports
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: cucumber-reports
          path: tests/appium-java/target/cucumber-reports/
```

### Jenkins Pipeline example

```groovy
pipeline {
    agent any
    parameters {
        choice(name: 'PLATFORM', choices: ['android', 'ios'], description: 'Target platform')
        string(name: 'APP_PATH', defaultValue: '/builds/latest/ActivityRanking.apk')
        string(name: 'TAGS', defaultValue: '', description: 'e.g. @autocomplete or @TC-01')
    }
    stages {
        stage('Test') {
            steps {
                dir('tests/appium-java') {
                    sh """
                        mvn test \
                          -DplatformName=${params.PLATFORM} \
                          -D${params.PLATFORM}.app=${params.APP_PATH} \
                          ${params.TAGS ? "-Dcucumber.filter.tags=\"${params.TAGS}\"" : ''}
                    """
                }
            }
        }
    }
    post {
        always {
            publishHTML(target: [
                reportDir: 'tests/appium-java/target/cucumber-reports',
                reportFiles: 'report.html',
                reportName: 'Cucumber Report'
            ])
        }
    }
}
```

---

## Troubleshooting

### `config.json not found on classpath`

The feature runner looks for `config.json` inside `src/test/resources/`.
Verify the file exists at:
```
tests/appium-java/src/test/resources/config.json
```

### `Could not start a new session` (Appium)

1. Confirm Appium is running: `curl http://127.0.0.1:4723/status`
2. Confirm the emulator/device is listed: `adb devices` (Android) or `xcrun simctl list` (iOS)
3. Verify `appPath` in `config.json` points to a valid `.apk` / `.app` file

### `UndefinedStepException`

Each Gherkin step must have exactly one matching step definition.  
Run with `--dry-run` to list unmatched steps without launching a device:

```bash
mvn test -DplatformName=android -Dcucumber.filter.tags="@TC-01" \
  -Dcucumber.options="--dry-run"
```

### `AmbiguousStepDefinitionsException`

Two step definitions match the same Gherkin text.  
Search for the conflicting pattern across all step-def classes:

```bash
grep -r "the conflicting step text" tests/appium-java/src/test/java/
```

### Parallel test failures (driver null)

Ensure page objects are never instantiated in step-def constructors.
All page access must go through `TestContext` lazy accessors called inside
step methods — never in the constructor body.

---

## Repository Layout at a Glance

```
assignment/
├── README.md                        ← you are here
├── manual-test-script.md            ← manual exploratory test guide
└── tests/
    └── appium-java/                 ← Maven project root
        ├── pom.xml
        ├── testng.xml
        └── src/test/
            ├── resources/
            │   ├── config.json
            │   └── features/
            └── java/com/activityranking/framework/
                ├── config/          ConfigLoader · DriverConfig
                ├── driver/          DriverManager
                ├── context/         TestContext
                ├── hooks/           Hooks
                ├── pages/           BasePage · SearchPage · ResultsPage
                ├── utils/           WaitUtils
                ├── stepdefs/        CommonSteps · AutocompleteSteps ·
                │                   SelectionSteps · ResultsSteps ·
                │                   NegativeAndEdgeSteps
                └── runners/         TestRunner
```

---

*Maintained by the Mobile QA Engineering team.*
