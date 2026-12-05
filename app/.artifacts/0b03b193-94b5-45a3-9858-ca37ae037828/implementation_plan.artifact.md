# Implementation Plan — Home Screen Place Recommendations (Chicago MVP)

## Goal Description
Implement the Home screen place recommendation feature adhering strictly to the Chicago MVP requirements:
- Pilot city check: Chicago area (Loop and surroundings). If outside Chicago, show *"Curiopath is not available in your area yet"*.
- "What are you in the mood for today?" form:
  - Interests: Preselected from onboarding. If no interest is selected, no places shown.
  - Budget in US Dollars (USD).
  - Available time today.
- Google Places API (New) Nearby Search (`v1/places:searchNearby`) using Retrofit in Chicago.
- Cost Estimation Procedure (3 steps: Google price range -> Google price level + category multiplier -> Default category range in USD), labeling estimated costs as *"Estimated"*.
- Rich descriptions: Default category phrase + Google rating & opening hours (e.g. *"A cozy spot... · Rated 4.6 · Open until 9 PM"*).
- Visit time: User's custom duration from `activityDurations` (or category default).
- Filtering: Minimum estimated cost $\le$ budget AND visit time $\le$ available time.

## User Review Required

> [!IMPORTANT]
> - **Chicago Pilot Geofencing**: Validates whether the user's location is within the Chicago area. If outside, displays *"Curiopath is not available in your area yet"*.
> - **Cost Estimation**: Implements the 3-step cost estimation in USD for Chicago categories with `"Estimated"` labels when applicable.
> - **UI Form & Recommendations**: Form at the top, followed by RecyclerView of recommended places.

## Proposed Changes

### [Models & Constants]
- **`ChicagoCategories.java` [NEW]**: Expand category definitions with provisional Chicago cost ranges (min/max USD), price level multipliers, default durations, and default description phrases.

### [API & Repository]
- **`ChicagoGeofence.java` [NEW]**: Helper to check if latitude/longitude is within the Chicago pilot region (Loop & surroundings).
- **`PlacesRepository.java` [MODIFY]**: Update Retrofit Nearby Search calls for Chicago, incorporating place ratings, opening hours, and price ranges/levels.
- **`CategoryMapper.java` [MODIFY]**: Implement 3-step cost estimation procedure and description formatting.

### [Home Screen UI]
- **`fragment_home.xml` [MODIFY]**: Add the "What are you in the mood for today?" form and recommendations list.
- **`HomeFragment.java` [MODIFY]**: Load user `interests` and `activityDurations` from Firestore, handle Chicago geofence validation, invoke Google Places API search, apply filtering, and populate `PlaceAdapter`.
- **`item_place.xml` [MODIFY]**: Update place card layout to display name, rich description, cost (with "Estimated" label), visit time, and heart favorite toggle.

## Verification Plan

### Automated Tests
- Run `gradle_build(commandLine="assembleDebug")` to verify compilation.

### Manual Verification
- Run app, complete onboarding, and open Home.
- Test Chicago pilot geofencing (mock location in Chicago vs outside Chicago).
- Test interest toggle, budget in USD, and available time filtering.
- Verify cost estimates and Google ratings/opening hours formatting.
