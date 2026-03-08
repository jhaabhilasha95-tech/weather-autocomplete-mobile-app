# Manual Test Script – Activity Ranking API (Mobile)

**Feature:** City-Based Weather Forecast Integration with Autocomplete
**Date:** 2026-03-08
**Tester:** _______________
**Platform:** Android / iOS
**Device / OS Version:** _______________
**App Build:** _______________

---

## Global Preconditions

- The Activity Ranking app is installed and launched on a real device or emulator/simulator.
- The device has a stable Wi-Fi or cellular internet connection.
- The Activity Ranking search screen is visible.
- Device date and time are set to automatic (correct current date).
- Screen orientation is set to **portrait** unless a test specifies otherwise.
- No VPN or proxy is active unless a specific test requires it.

---

## SECTION 1 – AUTOCOMPLETE FUNCTIONALITY

---

### TC-01 – Autocomplete suggestions appear dynamically as the user types

**Preconditions:**
- App is launched and the search screen is visible.
- Device has an active internet connection.

**Steps:**
1. Tap the city search field.
2. Type **"Lon"** (3 characters).
3. Observe the area below the search field.

**Expected Result:**
- The on-screen keyboard opens when the field is tapped.
- A dropdown list of autocomplete suggestions appears below the search field within **≤ 2 seconds**.
- The suggestion list contains **"London"** as one of the entries.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-02 – Autocomplete suggestions update with every keystroke

**Preconditions:**
- App is launched and the search screen is visible.
- Device has an active internet connection.

**Steps:**
1. Tap the search field and type **"Par"**.
2. Observe the suggestion list.
3. Continue typing until the field reads **"Paris"**.
4. Observe the suggestion list again.
5. Delete characters back until the field reads **"Pa"**.
6. Observe the suggestion list again.

**Expected Result:**
- After "Par": suggestions appear and include **"Paris"**.
- After "Paris": the list narrows to only Paris-related entries.
- After deleting to "Pa": the list broadens to include other cities starting with "Pa" (e.g., "Palermo", "Panama City").

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-03 – Autocomplete handles ambiguous / partial city names

**Preconditions:**
- App is launched and the search screen is visible.
- Device has an active internet connection.

**Steps:**
1. Tap the search field and type **"San"**.
2. Review the full suggestion list.

**Expected Result:**
- The autocomplete dropdown appears.
- The suggestion list includes at least: **San Francisco, San Diego, Santiago, San José**.
- Order of suggestions may vary.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-04 – Clearing the search field dismisses the autocomplete dropdown

**Preconditions:**
- App is launched and the search screen is visible.
- Autocomplete suggestions are currently visible (type "Ber" to trigger them).

**Steps:**
1. Confirm autocomplete suggestions are showing for **"Ber"**.
2. Tap the **clear (X) button** or manually delete all characters from the field.
3. Observe the screen.

**Expected Result:**
- The autocomplete dropdown disappears completely.
- The search field is empty.
- No stale suggestion text or list remains visible on screen.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-05 – Autocomplete requires a minimum of 3 characters to trigger

**Preconditions:**
- App is launched and the search screen is visible.
- Device has an active internet connection.

**Steps:**
1. Tap the search field and type **"L"** (1 character). Observe.
2. Type one more character so the field reads **"Lo"** (2 characters). Observe.
3. Type one more character so the field reads **"Lon"** (3 characters). Observe.

**Expected Result:**
- After typing "L": no autocomplete suggestions are displayed.
- After typing "Lo": no autocomplete suggestions are displayed.
- After typing "Lon": autocomplete suggestions appear.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-06 – iOS predictive keyboard does not conflict with app autocomplete *(iOS only)*

**Preconditions:**
- iOS device in use.
- Settings → General → Keyboard → **Predictive is ON**.
- App is launched and the search screen is visible.

**Steps:**
1. Tap the city search field.
2. Observe the keyboard and the area above it.
3. Type **"Tok"**.
4. Observe both the iOS prediction bar and the app's suggestion dropdown.

**Expected Result:**
- The keyboard opens with the iOS predictive suggestion bar visible above the keys.
- The **app's** autocomplete dropdown appears below the search field.
- The two suggestion sources are visually separate — no overlap or conflict.
- The app's dropdown contains **"Tokyo"**.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-07 – Android keyboard does not obscure the autocomplete dropdown *(Android only)*

**Preconditions:**
- Android device in use.
- Gboard or default system keyboard is active.
- App is launched and the search screen is visible.

**Steps:**
1. Tap the city search field.
2. Observe that the on-screen keyboard slides up from the bottom.
3. Type **"Mum"**.
4. Observe the position of the autocomplete dropdown relative to the keyboard.

**Expected Result:**
- The screen adjusts (scrolls or pans) so the autocomplete dropdown is fully visible above the keyboard.
- The suggestion list is readable and not hidden behind the keyboard.
- The list contains **"Mumbai"**.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

## SECTION 2 – CITY SELECTION & RANKING REQUEST

---

### TC-08 – Tapping an autocomplete suggestion triggers the 7-day ranking

**Preconditions:**
- App is launched and the search screen is visible.
- Device has an active internet connection.

**Steps:**
1. Tap the search field and type **"Lon"**.
2. Wait for autocomplete suggestions to appear.
3. Tap **"London"** from the suggestion list.
4. Observe the screen immediately after tapping.
5. Wait for the results to fully load.

**Expected Result:**
- A loading indicator (spinner or skeleton UI) appears immediately after tapping "London".
- Within **≤ 5 seconds**, ranked activity results for London are displayed on screen.
- The loading indicator disappears once results are shown.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-09 – Submitting a city via the keyboard Search button triggers the ranking

**Preconditions:**
- App is launched and the search screen is visible.
- Device has an active internet connection.

**Steps:**
1. Tap the search field and type the full city name **"Tokyo"**.
2. Tap the **Search / Enter / Submit** key on the on-screen keyboard.
3. Wait for results to load.

**Expected Result:**
- The app sends a request to fetch the 7-day activity ranking for Tokyo.
- Ranked activity results for Tokyo are displayed on screen.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-10 – Selected city name is displayed as a header above the results

**Preconditions:**
- App is launched and the search screen is visible.
- Device has an active internet connection.

**Steps:**
1. Search and select **"Berlin"** from autocomplete suggestions.
2. Wait for results to load.
3. Observe the top of the results screen.

**Expected Result:**
- A label or header at the top of the results screen clearly displays **"Berlin"** as the selected city.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-11 – Consecutive city searches fully replace previous results

**Preconditions:**
- App is launched and the search screen is visible.
- Device has an active internet connection.

**Steps:**
1. Search and select **"London"**. Wait for results to load.
2. Navigate back to the search field.
3. Search and select **"Tokyo"**. Wait for results to load.
4. Navigate back to the search field.
5. Search and select **"Sydney"**. Wait for results to load.

**Expected Result:**
- After selecting London: London results and city header are displayed.
- After selecting Tokyo: Tokyo results fully replace London results. No London data is visible.
- After selecting Sydney: Sydney results fully replace Tokyo results. City header shows "Sydney".

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

## SECTION 3 – 7-DAY ACTIVITY RANKING RESULTS

---

### TC-12 – Results contain exactly 7 days with all required fields

**Preconditions:**
- Results are displayed for a valid city (e.g., "London").

**Steps:**
1. Count the total number of day sections or cards on the results screen.
2. For each day card, check for the presence of a **Date** field.
3. For each day card, check for the presence of an **Activity Name** field.
4. For each day card, check for the presence of a **Rank** field.
5. For each day card, check for the presence of a **Reasoning** field.

**Expected Result:**
- Exactly **7 day entries** are shown — no more, no less.
- Every day card contains: a valid **date**, an **activity name**, a numeric **rank**, and a **reasoning** string.
- No field is blank, missing, or showing placeholder text.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-13 – All rank values are within the 1–10 scale

**Preconditions:**
- Results are displayed for any valid city.

**Steps:**
1. Scroll through all 7 day cards.
2. For each day and each activity entry, read the rank number.
3. Note any rank that appears outside the expected range.

**Expected Result:**
- Every rank is a **whole number between 1 and 10** inclusive.
- No rank value of 0, negative number, decimal, or value above 10 appears anywhere.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-14 – All four supported activities are present every day

**Preconditions:**
- Results are displayed for any valid city (e.g., "Denver").

**Steps:**
1. On Day 1, list all activities shown in that day's card.
2. Repeat for all 7 days.

**Expected Result:**
- Every day card lists exactly **4 activities**: Skiing, Surfing, Outdoor Sightseeing, Indoor Sightseeing.
- No activity is missing from any day.
- No extra or unlisted activity appears.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-15 – Reasoning text is meaningful and weather-related

**Preconditions:**
- Results are displayed for any valid city (e.g., "Zurich").

**Steps:**
1. Read the reasoning text for at least 5 activity entries across different days.
2. Note whether each string references weather conditions.
3. Compare reasoning text across different days.

**Expected Result:**
- Every reasoning string is non-empty.
- Each reasoning references at least one weather condition such as temperature, rain, snow, wind, cloud cover, or clear skies.
- Reasoning text varies across days where weather is different (not a static repeated phrase).

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-16 – Dates cover 7 consecutive days starting from tomorrow

**Preconditions:**
- Note today's date before starting this test.
- Results are displayed for any valid city.

**Steps:**
1. Record today's date (e.g., 2026-03-08).
2. Read the date on the first day card.
3. Read the dates on all 7 day cards in sequence.

**Expected Result:**
- The first date is **tomorrow** (e.g., 2026-03-09).
- The 7 dates are consecutive with no gaps or duplicates (e.g., Mar 9, 10, 11, 12, 13, 14, 15).
- All dates use a consistent format throughout.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-17 – Rankings reflect the climate of the selected city

**Preconditions:**
- App is launched and the search screen is visible.
- Device has an active internet connection.

**Steps:**
1. Search and select **"Aspen"**. View results. Note the average rank for Skiing vs Surfing across 7 days.
2. Search and select **"Honolulu"**. View results. Note the average rank for Surfing vs Skiing.
3. Search and select **"Reykjavik"**. View results. Note the average rank for Indoor Sightseeing vs Surfing.

**Expected Result:**
- Aspen: **Skiing** has a higher average rank than **Surfing**.
- Honolulu: **Surfing** has a higher average rank than **Skiing**.
- Reykjavik: **Indoor Sightseeing** has a higher average rank than **Surfing**.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

## SECTION 4 – WEATHER API VERIFICATION

---

### TC-18 – Weather data is fetched from the Open-Meteo API

**Preconditions:**
- A network proxy tool (Charles Proxy, mitmproxy, or Android Studio Network Inspector) is configured and actively capturing traffic from the test device.

**Steps:**
1. Search and select **"Rome"**. Wait for results to load.
2. Open the proxy tool and filter network requests by domain.
3. Inspect the request URL and query parameters of the weather API call.

**Expected Result:**
- At least one HTTPS request is made to **`api.open-meteo.com`**.
- The request includes **latitude** and **longitude** parameters.
- The request includes a **7-day forecast date range**.
- The coordinates approximately match Rome (latitude ≈ 41.9°N, longitude ≈ 12.5°E).

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

## SECTION 5 – MOBILE UI & INTERACTION

---

### TC-19 – User can scroll through all 7 days of results

**Preconditions:**
- Results are displayed for any valid city (e.g., "New York").

**Steps:**
1. Observe the results screen — some day cards are visible without scrolling.
2. Swipe up (scroll down) through the results list continuously.
3. Continue scrolling until no further content appears.
4. Scroll back up to the top.

**Expected Result:**
- All 7 day cards are reachable by scrolling.
- The last visible card's date matches the 7th expected day.
- Scrolling is smooth with no freezing or frame drops.
- Scrolling back to the top returns to the first day card.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-20 – Results display correctly with iOS Dynamic Type *(iOS only)*

**Preconditions:**
- iOS device in use.
- Go to Settings → Accessibility → Display & Text Size → Larger Text → set slider to **Extra Large**.
- Relaunch the app after changing the setting.

**Steps:**
1. Search for any valid city and wait for results to load.
2. Inspect the text on the activity cards (date, activity name, rank, reasoning).
3. Check for any text clipping, truncation, or overlapping elements.

**Expected Result:**
- Text across all cards is visibly larger than the default size, honouring the system font setting.
- No text is clipped, cut off without an ellipsis, or overlapping other UI elements.
- All cards remain readable and usable.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-21 – Results display correctly with Android font scaling *(Android only)*

**Preconditions:**
- Android device in use.
- Go to Settings → Display → Font Size → set to **Largest**.
- Relaunch the app after changing the setting.

**Steps:**
1. Search for any valid city and wait for results to load.
2. Inspect the text on the activity cards.
3. Check whether any horizontal scrolling is required to read the content.

**Expected Result:**
- Text is visibly larger, matching the system font size setting.
- No horizontal scrolling is needed to read any card.
- Content wraps correctly and the layout is not broken.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-22 – Screen rotation preserves the loaded results

**Preconditions:**
- Auto-rotate is enabled on the device.
- Results are fully loaded and displayed in **portrait** mode.

**Steps:**
1. Rotate the device to **landscape** orientation.
2. Observe whether results are still displayed.
3. Check all data fields (date, activity name, rank, reasoning) are visible.
4. Rotate the device back to **portrait** orientation.
5. Observe the screen again.

**Expected Result:**
- Results remain displayed after rotating to landscape — no loading indicator reappears.
- All data fields are visible and readable in landscape.
- Results remain displayed after rotating back to portrait — no re-fetch occurs.
- No crash or blank screen at any point.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

## SECTION 6 – LOADING & ASYNC STATES

---

### TC-23 – A loading indicator is shown while results are being fetched

**Preconditions:**
- App is launched and the search screen is visible.
- Device has an active internet connection.

**Steps:**
1. Select **"London"** from the autocomplete suggestions.
2. Observe the screen immediately after tapping.
3. Wait for the results to fully render.
4. Observe whether the loading indicator disappears.

**Expected Result:**
- A loading spinner or skeleton UI appears immediately after the city is selected.
- The loading indicator disappears once the results are fully displayed.
- No spinner or skeleton remains visible after results load.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-24 – Loading state persists correctly on a slow (2G) network

**Preconditions:**
- Network is throttled to 2G speed using one of: Android emulator Network Throttling, iOS Network Link Conditioner ("Very Bad Network"), or Charles Proxy bandwidth throttling.

**Steps:**
1. Select **"Cairo"** from the autocomplete suggestions.
2. Observe the loading indicator.
3. Wait and watch the screen for 15–30 seconds while data loads slowly.
4. Wait until results eventually arrive.

**Expected Result:**
- The loading indicator remains visible throughout the entire wait.
- The screen does not go blank, crash, or show a premature error during loading.
- Results render correctly once the data arrives.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

## SECTION 7 – NEGATIVE SCENARIOS

---

### TC-25 – No internet connection shows an offline error message

**Preconditions:**
- Turn off Wi-Fi **and** cellular data, or enable **Airplane Mode** on the device.

**Steps:**
1. Tap the search field and type **"London"**.
2. If cached suggestions appear, tap **"London"**.
3. If no suggestions appear, tap the keyboard Submit button.
4. Observe the screen.

**Expected Result:**
- An error message is displayed informing the user that a **network connection is required**.
- The app does not crash or display a blank screen.
- No raw error codes or stack traces are shown to the user.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-26 – API server failure shows a user-friendly error with a Retry button

**Preconditions:**
- Block `api.open-meteo.com` via a proxy tool, or configure a mock server to return **HTTP 500**.

**Steps:**
1. Select **"Madrid"** from the autocomplete suggestions.
2. Wait for the error to surface after the loading indicator.
3. Observe the error message content.
4. Look for a Retry button.

**Expected Result:**
- A user-friendly error message is displayed (e.g., "Unable to load data. Please try again.").
- No raw HTTP status codes or technical error details are visible to the user.
- A **"Retry"** button is present on screen and is tappable.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-27 – Tapping Retry after a failure successfully re-fetches data

**Preconditions:**
- TC-26 has been completed and the error state is visible on screen.
- Access to `api.open-meteo.com` has been **restored** before running this test.

**Steps:**
1. Tap the **"Retry"** button on the error screen.
2. Observe the loading indicator.
3. Wait for results to load.

**Expected Result:**
- The app re-attempts the data fetch and a loading indicator appears.
- The 7-day activity ranking for Madrid loads and is displayed successfully.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-28 – Invalid / unrecognised city name shows a meaningful error

**Preconditions:**
- App is launched and the search screen is visible.
- Device has an active internet connection.

**Steps:**
1. Type **"xyzzy12345"** in the search field.
2. Observe — confirm no autocomplete suggestions appear.
3. Tap the keyboard **Search / Submit** button.
4. Observe the screen.

**Expected Result:**
- No autocomplete suggestions appear for the invalid input.
- A message is displayed such as: **"City not found. Please try another name."**
- The search screen remains active and usable — the user can clear and try again.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-29 – Submitting an empty search field is blocked with a validation message

**Preconditions:**
- App is launched and the search field is **empty**.

**Steps:**
1. Without typing anything, tap the **Search / Submit** key on the on-screen keyboard.
2. Observe the screen.

**Expected Result:**
- No API request is made.
- A validation message is displayed (e.g., "Please enter a city name.").
- The app does not navigate away from the search screen or crash.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-30 – Special characters and diacritics are handled gracefully

**Preconditions:**
- App is launched and the search screen is visible.
- Device has an active internet connection.

**Steps:**
1. Type **"Tōkyō"** (with macrons) in the search field. Observe autocomplete.
2. Clear the field and type **"São Paulo"**. Observe autocomplete.
3. Clear the field and type **"Zürich"**. Observe autocomplete.
4. Select any matched suggestion and wait for results.

**Expected Result:**
- The app does not crash for any of the inputs.
- Each input returns relevant suggestions (e.g., "Tokyo", "São Paulo", "Zurich") via fuzzy matching or Unicode normalisation.
- Selecting a suggestion loads results correctly.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-31 – Rapid typing and backspacing does not produce stale suggestions

**Preconditions:**
- App is launched and the search screen is visible.
- Device has an active internet connection.

**Steps:**
1. Type **"Lond"** quickly in the search field.
2. Immediately backspace until the field reads **"Lo"**.
3. Immediately type **"s"** so the field now reads **"Los"**.
4. Observe the autocomplete suggestions.

**Expected Result:**
- The final suggestion list reflects **"Los"** (e.g., "Los Angeles").
- No stale suggestions for "Lond" or "London" remain in the list.
- No duplicate or flickering entries are visible.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

## SECTION 8 – EDGE CASES

---

### TC-EC-01 – Very long input string (200+ characters)

**Preconditions:**
- App is launched and the search screen is visible.
- Device has an active internet connection.

**Steps:**
1. Paste or type a string of **200+ characters** into the search field.
2. Observe how the field handles the input.
3. Observe the autocomplete area.
4. Tap the **Submit** button.

**Expected Result:**
- The field either enforces a character limit (truncates) or accepts the full string without crashing.
- No autocomplete suggestions appear.
- No crash, freeze, or layout overflow occurs.
- A "City not found" message is displayed on submit.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-EC-02 – Numeric-only and emoji input

**Preconditions:**
- App is launched and the search screen is visible.
- Device has an active internet connection.

**Steps:**
1. Type **"12345"** in the search field. Tap Submit.
2. Clear the field. Type **"🏔️🌊"** (emojis). Tap Submit.

**Expected Result:**
- No meaningful autocomplete suggestions appear for either input.
- The app does not crash for either input.
- A "City not found" message is displayed for both submissions.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-EC-03 – App backgrounded while loading is in progress

**Preconditions:**
- App is launched and the search screen is visible.
- Device has an active internet connection.

**Steps:**
1. Select a city from the autocomplete suggestions.
2. While the **loading spinner is still visible**, press the device **Home button** to background the app.
3. Wait **5 seconds**.
4. Reopen the app from the recent apps / task switcher.

**Expected Result:**
- The app resumes without crashing.
- Either the results have loaded and are displayed, or the loading indicator is still showing and results arrive shortly after.
- No blank screen or frozen state.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-EC-04 – App backgrounded after results are fully loaded

**Preconditions:**
- Results are fully loaded and visible on screen.

**Steps:**
1. Press the **Home button** to send the app to the background.
2. Wait **30 seconds**.
3. Reopen the app from the recent apps / task switcher.

**Expected Result:**
- The previously loaded results are still displayed on screen.
- No data loss occurs.
- The app does not automatically re-fetch the data.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-EC-05 – Network switches from Wi-Fi to Cellular mid-request

**Preconditions:**
- Device is connected to **Wi-Fi**.
- Cellular data is also available and enabled on the device.

**Steps:**
1. Select a city from autocomplete. Loading begins over Wi-Fi.
2. While the loading indicator is visible, turn **off Wi-Fi** (device falls back to cellular automatically).
3. Observe whether results still load.

**Expected Result:**
- The network handover happens seamlessly.
- Results load successfully over cellular.
- No error message is shown (unless cellular data also has no connectivity).

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-EC-06 – Duplicate city name in different countries shows distinct entries

**Preconditions:**
- App is launched and the search screen is visible.
- Device has an active internet connection.

**Steps:**
1. Type **"Springfield"** in the search field.
2. Observe the autocomplete suggestions.
3. Select **"Springfield, IL"** and view results.
4. Go back, search again and select **"Springfield, MO"**. View results.

**Expected Result:**
- The suggestion list shows multiple Springfield entries, each differentiated by state or country (e.g., "Springfield, IL", "Springfield, MO", "Springfield, UK").
- Selecting each returns results for the correct and distinct geographic location.
- Weather data differs between the two Springfield selections.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-EC-07 – User navigates away mid-load, then searches a new city

**Preconditions:**
- App is launched and the search screen is visible.
- Device has an active internet connection.

**Steps:**
1. Select a city → the loading indicator appears.
2. Immediately tap **Back** or tap the search field before results finish loading.
3. Search for and select a **different city**.
4. Wait for results to load.

**Expected Result:**
- The previous (cancelled) request does not appear.
- No orphaned loading indicators remain on screen.
- Only the newly selected city's results are displayed.
- The app does not crash.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-EC-08 – Results are correct when device uses a non-UTC time zone and non-English locale

**Preconditions:**
- Set the device to a **non-English locale** (e.g., Japanese) and a **non-UTC time zone** (e.g., UTC+9, Tokyo).
- Relaunch the app after changing the settings.

**Steps:**
1. Note the current local date on the device.
2. Search for any valid city and wait for results to load.
3. Check the dates shown on the 7 result cards.
4. Check all text content on the result cards.

**Expected Result:**
- The 7 dates start from **tomorrow in the device's local time zone** with no off-by-one errors.
- Activity names and reasoning text display without garbled or missing characters.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-EC-09 – Low memory does not crash the app

**Preconditions:**
- Open several memory-intensive apps (browser with many tabs, camera, navigation) to reduce available memory.
- Switch back to the Activity Ranking app.

**Steps:**
1. Attempt a new city search in the Activity Ranking app.
2. Select a city and wait for results.
3. If the OS had terminated the app, relaunch it manually.

**Expected Result:**
- If the app is still running: it is responsive, search works, and results load.
- If the OS had killed the app: it cold-starts gracefully without crashing and returns to the search screen.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

### TC-EC-10 – Double-tapping a suggestion fires only one API request

**Preconditions:**
- App is launched and the search screen is visible.
- Device has an active internet connection.
- A network proxy tool is running to monitor requests (optional but recommended).

**Steps:**
1. Type **"Lon"** in the search field.
2. When the suggestion list appears, **double-tap "London"** in rapid succession.
3. Observe the screen and (if proxy is active) check the network request count.

**Expected Result:**
- Only **one** API request is fired for London.
- No duplicate results appear.
- A single set of results for London is displayed.

**Result:** Pass ☐ / Fail ☐
**Remark:**

---

## Test Execution Summary

| Section | Test Cases | Passed | Failed | Blocked | Not Run |
|---------|:----------:|:------:|:------:|:-------:|:-------:|
| 1 – Autocomplete | TC-01 to TC-07 | | | | |
| 2 – City Selection | TC-08 to TC-11 | | | | |
| 3 – Results Validation | TC-12 to TC-17 | | | | |
| 4 – API Verification | TC-18 | | | | |
| 5 – Mobile UI | TC-19 to TC-22 | | | | |
| 6 – Loading / Async | TC-23 to TC-24 | | | | |
| 7 – Negative Scenarios | TC-25 to TC-31 | | | | |
| 8 – Edge Cases | TC-EC-01 to TC-EC-10 | | | | |
| **TOTAL** | **41** | | | | |

---

**Tested By:** _______________
**Date:** _______________
**Overall Verdict:** Pass / Fail / Conditional Pass

**Defects Logged:**

| Defect ID | TC Reference | Severity | Summary |
|-----------|-------------|----------|---------|
| | | | |
| | | | |

**Additional Notes:**

_______________________________________________________________
_______________________________________________________________
