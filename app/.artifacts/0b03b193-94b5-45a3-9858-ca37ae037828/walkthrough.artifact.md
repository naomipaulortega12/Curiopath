# Walkthrough — Open Route in Google Maps (Itinerary Tab)

## Changes Completed

### [Google Maps Route Integration]
- **`fragment_itinerary.xml`**: Added the **"Open route in Google Maps"** button (`btnOpenRoute`), styled consistently in purple (`#281848`) with bold Manrope typography.
- **`ItineraryFragment.java`**:
  - Validates that the itinerary contains at least 2 places. If < 2 places, shows Toast: `"Add at least 2 places to see a route"`.
  - Constructs the Google Maps walking directions URL (`https://www.google.com/maps/dir/?api=1&origin=LAT,LNG&destination=LAT,LNG&waypoints=LAT,LNG%7CLAT,LNG&travelmode=walking`).
  - Automatically caps intermediate waypoints at 9 stops (notifying the user if truncated) to comply with Google Maps platform limits, ensuring URL length stays well under 2,048 characters.
  - Fires `Intent.ACTION_VIEW` inside a `try/catch` for `ActivityNotFoundException` with fallback Toast: `"Could not open Google Maps"`.
  - Reflects the live ordered state of the current itinerary (including up/down reordering).

## Verification Results

### Automated Build
- Executed `assembleDebug` — **Build finished successfully.**
