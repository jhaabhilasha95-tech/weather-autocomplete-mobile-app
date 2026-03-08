# ============================================================
# BDD TEST CRITERIA – GHERKIN
# Feature : Activity Ranking API – City-Based Weather Forecast
#           with Autocomplete (Mobile)
# Platforms: Android & iOS
# ============================================================

Feature: Activity Ranking API – City-Based Weather Forecast with Autocomplete

  As a mobile app user
  I want to type a city name and receive a ranked list of activities for the next 7 days
  So that I can plan weather-appropriate activities quickly

  # ------------------------------------------------------------
  # BACKGROUND – runs before every scenario
  # ------------------------------------------------------------

  Background:
    Given the Activity Ranking app is installed and launched on a mobile device
    And the device has an active internet connection
    And the user is on the Activity Ranking search screen

  # ============================================================
  # SECTION 1 – AUTOCOMPLETE BEHAVIOUR
  # ============================================================

  @TC-01 @autocomplete @android @ios
  Scenario: Autocomplete suggestions appear within 2 seconds of typing
    When the user taps the city search field
    And the user types "Lon"
    Then the autocomplete suggestion list should be visible within 2 seconds
    And the suggestion list should contain "London"

  # ------------------------------------------------------------

  @TC-02 @autocomplete @android @ios
  Scenario: Autocomplete suggestion list updates with each keystroke
    When the user types "Par" in the city search field
    Then the suggestion list should include "Paris"
    When the user types "is" continuing from "Par"
    Then the suggestion list should narrow to entries matching "Paris"
    When the user deletes characters back to "Pa"
    Then the suggestion list should broaden to include other cities starting with "Pa"

  # ------------------------------------------------------------

  @TC-03 @autocomplete @android @ios
  Scenario: Autocomplete returns multiple matches for an ambiguous city prefix
    When the user types "San" in the city search field
    Then the suggestion list should include all of the following cities:
      | city          |
      | San Francisco |
      | San Diego     |
      | Santiago      |
      | San José      |

  # ------------------------------------------------------------

  @TC-04 @autocomplete @android @ios
  Scenario: Autocomplete suggestion list dismisses when the search field is cleared
    When the user types "Ber" in the city search field
    Then the autocomplete suggestion list should be visible
    When the user clears the search field
    Then the autocomplete suggestion list should not be visible
    And the search field should be empty

  # ------------------------------------------------------------

  @TC-05 @autocomplete @android @ios
  Scenario: Autocomplete does not trigger until 3 characters are entered
    When the user types "L" in the city search field
    Then the autocomplete suggestion list should not be visible
    When the user types "o" continuing from "L"
    Then the autocomplete suggestion list should not be visible
    When the user types "n" continuing from "Lo"
    Then the autocomplete suggestion list should be visible

  # ------------------------------------------------------------

  @TC-06 @autocomplete @ios
  Scenario: App autocomplete is independent of the iOS predictive keyboard bar
    Given the iOS predictive keyboard is enabled in device settings
    When the user taps the city search field
    Then the iOS predictive keyboard bar should be visible above the keys
    When the user types "Tok" in the city search field
    Then the app autocomplete dropdown should appear below the search field
    And the app suggestion list should contain "Tokyo"
    And the app dropdown should not overlap the iOS predictive keyboard bar

  # ------------------------------------------------------------

  @TC-07 @autocomplete @android
  Scenario: App autocomplete dropdown is not obscured by the Android keyboard
    Given the Android on-screen keyboard is displayed
    When the user types "Mum" in the city search field
    Then the screen should adjust so the autocomplete dropdown is visible above the keyboard
    And the suggestion list should contain "Mumbai"

  # ============================================================
  # SECTION 2 – CITY SELECTION & 7-DAY RANKING REQUEST
  # ============================================================

  @TC-08 @selection @android @ios
  Scenario: Tapping an autocomplete suggestion triggers the 7-day ranking request
    When the user types "Lon" in the city search field
    And the user taps "London" from the autocomplete suggestion list
    Then a loading indicator should be displayed immediately
    And the 7-day activity ranking results for "London" should be displayed within 5 seconds
    And the loading indicator should disappear once results are shown

  # ------------------------------------------------------------

  @TC-09 @selection @android @ios
  Scenario: Submitting a city name via the keyboard search button triggers the ranking
    When the user types "Tokyo" in the city search field
    And the user taps the keyboard Search or Submit button
    Then the 7-day activity ranking results for "Tokyo" should be displayed

  # ------------------------------------------------------------

  @TC-10 @selection @android @ios
  Scenario: The selected city name is shown as a header above the results
    When the user selects "Berlin" from the autocomplete suggestion list
    And the results are displayed
    Then a header or label should show "Berlin" as the selected city

  # ------------------------------------------------------------

  @TC-11 @selection @android @ios
  Scenario: Selecting a new city replaces the previous results entirely
    When the user selects "London" and the results are displayed
    And the user returns to the search screen
    And the user selects "Tokyo"
    Then the results for "Tokyo" should be displayed
    And no data from "London" should remain visible on screen

  # ============================================================
  # SECTION 3 – 7-DAY ACTIVITY RANKING RESULTS
  # ============================================================

  @TC-12a @results @android @ios
  Scenario: Results contain exactly 7 days
    Given the user has selected "London" and results are displayed
    Then the results list should contain exactly 7 day entries

  # ------------------------------------------------------------

  @TC-12b @results @android @ios
  Scenario: Each day entry contains all four required fields
    Given the user has selected "London" and results are displayed
    Then each of the 7 day entries should include the following fields:
      | field     |
      | date      |
      | activity  |
      | rank      |
      | reasoning |

  # ------------------------------------------------------------

  @TC-13 @results @android @ios
  Scenario: All activity rank values are between 1 and 10
    Given the user has selected "Sydney" and results are displayed
    Then every activity rank value across all 7 days should be between 1 and 10 inclusive

  # ------------------------------------------------------------

  @TC-14 @results @android @ios
  Scenario: All four supported activities are ranked each day
    Given the user has selected "Denver" and results are displayed
    Then each of the 7 days should include a ranking for all of the following activities:
      | activity            |
      | Skiing              |
      | Surfing             |
      | Outdoor Sightseeing |
      | Indoor Sightseeing  |

  # ------------------------------------------------------------

  @TC-15 @results @android @ios
  Scenario: The reasoning field contains a meaningful weather-related description
    Given the user has selected "Zurich" and results are displayed
    Then each activity entry should have a non-empty reasoning string
    And each reasoning string should reference a weather condition such as temperature, rain, snow, wind, or sky cover

  # ------------------------------------------------------------

  @TC-16 @results @android @ios
  Scenario: Result dates are 7 consecutive days starting from tomorrow
    Given the user knows today's date
    When the user selects "Paris" and results are displayed
    Then the first result date should be tomorrow's date
    And the 7 result dates should be consecutive with no gaps or duplicates

  # ------------------------------------------------------------

  @TC-17 @results @android @ios
  Scenario Outline: Rankings reflect the expected climate of the selected city
    When the user selects "<city>" and results are displayed
    Then the average rank for "<higher_ranked_activity>" should be greater than the average rank for "<lower_ranked_activity>"

    Examples:
      | city      | higher_ranked_activity | lower_ranked_activity |
      | Aspen     | Skiing                 | Surfing               |
      | Honolulu  | Surfing                | Skiing                |
      | Reykjavik | Indoor Sightseeing     | Surfing               |

  # ============================================================
  # SECTION 4 – WEATHER API VERIFICATION
  # ============================================================

  @TC-18 @api @android @ios
  Scenario: The app fetches weather data from the Open-Meteo API
    Given network traffic monitoring is active on the device
    When the user selects "Rome" and the ranking request is fired
    Then an HTTPS request should be made to "api.open-meteo.com"
    And the request should include a latitude parameter
    And the request should include a longitude parameter
    And the request should include a 7-day forecast date range

  # ============================================================
  # SECTION 5 – MOBILE UI & INTERACTION
  # ============================================================

  @TC-19 @ui @android @ios
  Scenario: The user can scroll through all 7 day result cards
    Given the user has selected "New York" and results are displayed
    When the user scrolls down through the results list
    Then all 7 day cards should be reachable by scrolling

  # ------------------------------------------------------------

  @TC-20 @ui @ios
  Scenario: Results display correctly when iOS Dynamic Type is set to Extra Large
    Given the iOS device has Dynamic Type set to "Extra Large"
    When the user selects a city and results are displayed
    Then the text on all activity cards should be scaled to the "Extra Large" size
    And no text should be clipped or overlapping

  # ------------------------------------------------------------

  @TC-21 @ui @android
  Scenario: Results display correctly when Android font size is set to Largest
    Given the Android device font size is set to "Largest"
    When the user selects a city and results are displayed
    Then the text on all activity cards should be scaled to the "Largest" size
    And the layout should remain usable without requiring horizontal scrolling

  # ------------------------------------------------------------

  @TC-22 @ui @android @ios
  Scenario: Screen rotation from portrait to landscape preserves results
    Given the user has selected "Tokyo" and results are displayed in portrait mode
    When the user rotates the device to landscape orientation
    Then the results should still be displayed without re-fetching
    And all data fields should remain visible in landscape
    When the user rotates the device back to portrait orientation
    Then the results should still be displayed without re-fetching

  # ============================================================
  # SECTION 6 – LOADING & ASYNC STATES
  # ============================================================

  @TC-23 @loading @android @ios
  Scenario: A loading indicator is shown while the ranking data is being fetched
    When the user selects "London" from the autocomplete suggestion list
    Then a loading spinner or skeleton UI should be visible immediately
    And the loading indicator should disappear once the results are fully rendered

  # ------------------------------------------------------------

  @TC-24 @loading @android @ios
  Scenario: The loading state persists correctly on a throttled 2G network
    Given the device network is throttled to 2G speed
    When the user selects "Cairo" from the autocomplete suggestion list
    Then the loading indicator should remain visible until the data arrives
    And the app should not crash or display a blank screen during loading

  # ============================================================
  # SECTION 7 – NEGATIVE SCENARIOS
  # ============================================================

  @TC-25 @negative @android @ios
  Scenario: An offline error message is shown when there is no internet connection
    Given the device has no internet connection
    When the user types "London" in the city search field
    Then an error message should be shown informing the user that a network connection is required
    And the app should not crash

  # ------------------------------------------------------------

  @TC-26 @negative @android @ios
  Scenario: A user-friendly error and Retry button are shown when the API fails
    Given the Open-Meteo API is unreachable
    When the user selects "Madrid" from the autocomplete suggestion list
    Then a user-friendly error message should be displayed
    And a "Retry" button should be visible on screen

  # ------------------------------------------------------------

  @TC-27 @negative @android @ios
  Scenario: Tapping Retry after an API failure re-fetches the ranking data
    Given an API failure error is displayed for "Madrid"
    And the Open-Meteo API has been restored
    When the user taps the "Retry" button
    Then the app should attempt to fetch the 7-day ranking for "Madrid" again
    And the results for "Madrid" should be displayed

  # ------------------------------------------------------------

  @TC-28 @negative @android @ios
  Scenario: An unrecognised city name shows a city-not-found message
    When the user types "xyzzy12345" in the city search field
    Then no autocomplete suggestions should be displayed
    When the user taps the keyboard Submit button
    Then the app should display a city-not-found message
    And the search screen should remain active

  # ------------------------------------------------------------

  @TC-29 @negative @android @ios
  Scenario: Submitting an empty search field is blocked with a validation message
    When the user taps the keyboard Submit button without entering any text
    Then no API request should be made
    And the app should display a prompt asking the user to enter a city name

  # ------------------------------------------------------------

  @TC-30 @negative @android @ios
  Scenario: Special characters and diacritics in the search field do not crash the app
    When the user types "Tōkyō" in the city search field
    Then the app should not crash
    And the suggestion list should include "Tokyo" or an equivalent match

  # ------------------------------------------------------------

  @TC-31 @negative @android @ios
  Scenario: Rapid typing and backspacing does not leave stale suggestions
    When the user rapidly types "Lond" in the city search field
    And the user backspaces to "Lo"
    And the user types "s" so the field reads "Los"
    Then the autocomplete suggestion list should reflect "Los"
    And no stale suggestions for "Lond" or "London" should be visible

  # ============================================================
  # SECTION 8 – EDGE CASES
  # ============================================================

  @TC-EC-01 @edge @android @ios
  Scenario: A very long input string does not crash the app
    When the user enters a string of more than 200 characters in the city search field
    Then the app should not crash or freeze
    And a city-not-found message should be displayed on submit

  # ------------------------------------------------------------

  @TC-EC-02a @edge @android @ios
  Scenario: Numeric-only input does not crash the app
    When the user types "12345" in the city search field
    And the user taps the keyboard Submit button
    Then the app should not crash
    And a city-not-found message should be displayed

  # ------------------------------------------------------------

  @TC-EC-02b @edge @android @ios
  Scenario: Emoji input does not crash the app
    When the user types "🏔️🌊" in the city search field
    And the user taps the keyboard Submit button
    Then the app should not crash
    And a city-not-found message should be displayed

  # ------------------------------------------------------------

  @TC-EC-03 @edge @android @ios
  Scenario: Backgrounding the app during loading and resuming does not crash the app
    When the user selects "Cairo" and loading begins
    And the user sends the app to the background
    And the user resumes the app after 5 seconds
    Then the app should be in a usable state
    And results should either be displayed or still loading

  # ------------------------------------------------------------

  @TC-EC-04 @edge @android @ios
  Scenario: Results are preserved after the app is backgrounded and resumed
    Given the user has selected "London" and results are fully displayed
    When the user sends the app to the background
    And the user resumes the app after 30 seconds
    Then the results for "London" should still be displayed
    And no automatic re-fetch should have occurred

  # ------------------------------------------------------------

  @TC-EC-05 @edge @android @ios
  Scenario: Network switching from Wi-Fi to cellular mid-request does not fail
    Given the device is connected to Wi-Fi
    And cellular data is also available on the device
    When the user selects a city from the autocomplete suggestion list
    And the loading indicator is visible
    And the user turns off Wi-Fi so the device falls back to cellular
    Then the results should still load successfully over cellular
    And no error message should be shown

  # ------------------------------------------------------------

  @TC-EC-06 @edge @android @ios
  Scenario: A city with the same name in multiple countries shows distinct suggestions
    When the user types "Springfield" in the city search field
    Then the suggestion list should show multiple "Springfield" entries differentiated by country or state
    When the user selects "Springfield, IL"
    Then the results should reflect the weather data for "Springfield, Illinois"

  # ------------------------------------------------------------

  @TC-EC-07 @edge @android @ios
  Scenario: Navigating away mid-load then searching a new city shows only new results
    When the user selects "Paris" and loading begins
    And the user navigates back to the search screen before results load
    And the user selects "Rome"
    Then only the results for "Rome" should be displayed
    And no results or loading indicator for "Paris" should remain

  # ------------------------------------------------------------

  @TC-EC-08 @edge @android @ios
  Scenario: Result dates are correct when device uses a non-UTC time zone and non-English locale
    Given the device locale is set to a non-English language
    And the device time zone is set to a non-UTC time zone
    When the user selects a city and results are displayed
    Then the 7 result dates should start from tomorrow in the device local time zone
    And no date off-by-one error should occur
    And all text on result cards should render without garbled or missing characters

  # ------------------------------------------------------------

  @TC-EC-09 @edge @android @ios
  Scenario: The app remains stable under low memory conditions
    Given the device has reduced available memory due to other running apps
    When the user performs a city search in the Activity Ranking app
    And the user selects a city and waits for results
    Then the app should not crash
    And the results should be displayed successfully

  # ------------------------------------------------------------

  @TC-EC-10 @edge @android @ios
  Scenario: Double-tapping a suggestion fires only one API request
    When the user types "Lon" in the city search field
    And the user double-taps "London" in the suggestion list
    Then only one API request should be made for "London"
    And only one set of results should be displayed
