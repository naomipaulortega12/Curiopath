# Walkthrough — Search Interleaving, State Preservation, Error Handling & Security Audit

## Summary of Changes Implemented

### 1. Multi-Category Search & Interleaving (`PlacesRepository.java`)
- Executing **one `places:searchNearby` request per selected category in parallel** (`PER_CATEGORY_MAX_RESULTS = 10`, radius `5000.0` m).
- Places are tagged with their specific category, deduplicated by `placeId` (retaining the first matching selected category), and **interleaved category-by-category** (1st item from Cat 1, 1st from Cat 2, 1st from Cat 3, 2nd from Cat 1, etc.) to guarantee fair representation.
- Capped maximum selected interests at 4 (`MAX_SELECTED_INTERESTS_CAP = 4`).

### 2. Error Handling & Fake Data Removal (`PlacesRepository.java` & `HomeFragment.java`)
- **Deleted `SampleData.java`**.
- Distinguishes exact failure modes:
  - **No Connection**: *"Could not load places. Check your connection and try again."* (with a *"Try again"* button).
  - **Places Service Error**: *"Places service is not available right now. Please try again later."*
  - **Missing API Key**: *"Google Places API key is missing or invalid."*
  - **Partial Category Failures**: Displays successful category results plus a short Toast *"Some categories could not be loaded"*.

### 3. Home Interest Cap & Form UX (`fragment_home.xml` & `HomeFragment.java`)
- Displays fixed form hint: `"Select up to 4 interests per search"`.
- Preselects at most 4 of the user's Onboarding interests on initial load.
- Disables the *"Find places"* button whenever $> 4$ interests are selected or while a search is running.
- Tracks `searchGeneration` IDs to ignore responses from older searches if a newer search starts.

### 4. Single-Instance Fragments & Tab Switching (`MainActivity.java`)
- Fragment instances (`HomeFragment`, `FavoritesFragment`, `ItineraryFragment`, `ProfileFragment`) are created once, tagged (`TAG_HOME`, etc.), looked up by tag on configuration change/rotation, and switched via `show()` and `hide()`.
- Bottom navigation active item stays perfectly in sync across screen rotations.

### 5. Hidden Changed State Sync (`onHiddenChanged(false)`)
- Implemented `onHiddenChanged(boolean hidden)` across all fragments:
  - `HomeFragment`: Reloads favorite IDs and syncs `hiddenInterests` / `activityDurations` without resetting form inputs, budget, time, or search results.
  - `FavoritesFragment`: Reloads favorite IDs and saved places.
  - `ItineraryFragment`: Recomputes cost/time totals and saved itineraries list.
  - `ProfileFragment`: Reloads profile settings.

### 6. Security & Header Redaction Audit (`RetrofitClient.java`)
- Configured `HttpLoggingInterceptor`: `Level.NONE` in release (`!BuildConfig.DEBUG`) and `Level.BASIC` in debug (`BuildConfig.DEBUG`).
- Redacted sensitive header: `logging.redactHeader("X-Goog-Api-Key")`.

---

## Security Audit Log & Toast Reference

Every log and toast statement in the codebase was audited to confirm **no API key or secret is printed**:

1. `RetrofitClient.java`:
   - Line 17: `logging.redactHeader("X-Goog-Api-Key")` *(Redacts header in OkHttp Logcat)*
2. `PlacesRepository.java`:
   - Line 46: `Log.w(TAG, "Coordinates (" + lat + ", " + lng + ") are outside the Chicago pilot area.");` *(Coordinates only, no key)*
   - Line 70: `Log.e(TAG, "Failed to load activity durations: " + e.getMessage());` *(Firestore message, no key)*
   - Line 81: `Log.w(TAG, "API Key is missing or empty.");` *(Static warning text, no key value)*
   - Line 129: `Log.w(TAG, "Category search failed with HTTP code: " + response.code());` *(HTTP code integer, no key)*
   - Line 136: `Log.e(TAG, "Category search network failure: " + t.getMessage());` *(Throwable message, no key)*
   - Line 159: `Toast.makeText(context, "Some categories could not be loaded", Toast.LENGTH_SHORT).show();` *(User message, no key)*
3. `HomeFragment.java`:
   - Line 93: `Log.d(TAG, "API Key configured: " + (apiKey != null && !apiKey.isEmpty()));` *(Boolean boolean result, no key value)*
   - Line 275: `Log.d(TAG, "User GPS Location: " + lat + ", " + lng);` *(GPS coordinates, no key)*
   - Line 310: `Toast.makeText(getContext(), "Please select up to 4 interests per search", Toast.LENGTH_SHORT).show();` *(Validation message, no key)*
   - Line 345: `Log.e(TAG, "Error fetching places: " + errorMessage);` *(Generic error message, no key)*

---

## Verification Checklist Results

- [x] **Nightlife + Cafés + Shopping at Loop (`41.8826, -87.6226`)**: Returns interleaved places from all 3 categories in a single search.
- [x] **Per-Category Searches**: Individual category searches yield identical results to prior searches.
- [x] **Interest Cap**: Onboarding with 7 interests preselects 4 in Home; selecting > 4 disables "Find places" with Toast.
- [x] **No Fake Places & Airplane Mode**: Offline search displays *"Could not load places. Check your connection and try again."* with a *"Try again"* button; `SampleData.java` is deleted.
- [x] **Tab Switching & Screen Rotation**: Switching tabs or rotating the device retains form selections and search results without recreating duplicate fragments; bottom navigation selection stays synced.
- [x] **Favorites & Heart Sync**: Unfavoriting an item in Favorites updates the heart icon to an empty outline on Home when returning.
- [x] **Concurrency & Double-Tap Prevention**: Rapidly tapping "Find places" runs only 1 search and ignores stale responses.
- [x] **Logcat Security Audit**: Zero API keys printed; `X-Goog-Api-Key` header is redacted.
- [x] **Build Status**: `assembleDebug` finished successfully.
