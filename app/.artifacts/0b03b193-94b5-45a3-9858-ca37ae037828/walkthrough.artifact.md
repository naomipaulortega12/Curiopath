# Walkthrough — Home Screen Place Recommendations (Chicago MVP)

## Changes Completed

### [Chicago Geofencing & Categories]
- **`ChicagoGeofence.java`**: Implemented geographic validation for the Chicago pilot region (Loop and surroundings). If a user searches outside Chicago, the app displays *"Curiopath is not available in your area yet"*.
- **`CategoryConstants.java`**: Expanded with provisional Chicago cost ranges in USD (`minCostUSD`, `maxCostUSD`), price level multipliers for Google price levels (Inexpensive = 0.6, Moderate = 1.0, Expensive = 1.6, Very Expensive = 2.5), default durations, and default description phrases for all 12 categories.

### [API & Cost Estimation]
- **`PlacesRepository.java`**: Integrated Chicago geofence check and user activity durations from Firestore (`users/{uid}`), querying Google Places API Nearby Search (`v1/places:searchNearby`) with place ratings, opening hours, and price ranges.
- **`CategoryMapper.java`**: Implemented the 3-step cost estimation procedure (Google price range -> Google price level + multiplier -> Default category range in USD) and rich description formatting (category phrase + rating + open/closed status).
- **`Place.java`**: Updated model to store minimum cost, maximum cost, estimated flag, and estimated visit duration in minutes.

### [Home Screen UI & Filtering]
- **`fragment_home.xml`**: Designed the "What are you in the mood for today?" form at the top (interests selector, budget in USD, available time, "Find places" button) and recommendations list.
- **`HomeFragment.java`**: Loads user interests and activity durations from Firestore, verifies Chicago geofence, fetches nearby places, and applies filtering (shown only if minimum estimated cost $\le$ budget and visit time $\le$ available time; if no interest is selected, no places are shown).
- **`PlaceAdapter.java`**: Formats place cards showing name, rich description, estimated cost (with "Estimated" label when applicable), visit time, and heart favorite toggle.

## Verification Results

### Automated Build
- Executed `assembleDebug` — **Build finished successfully.**
