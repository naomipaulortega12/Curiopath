# Implementation Plan — Profile Tab (Chicago MVP - Approved with Clarifications)

## User Review & Approved Clarifications
1. **Home Preselection**: In Home, preselected interests must be only those in `interests` (from Onboarding) that are not in `hiddenInterests`. Do not preselect all visible interests.
2. **Resume Reloading**: Reloading in `onResume` must not reset the form or results. Only reload `hiddenInterests` and `activityDurations`, remove from current selection any interest that is now hidden, and keep everything else (selection, budget, time, results) as it is. Apply initial preselection only the first time Home opens.
3. **Logout & In-Memory Reset**: On logout, call `ItineraryManager.getInstance().clear()` and reset any other in-memory user data.
4. **Name & Password Reset**: Trim name and reject empty names; reuse password reset method as Login screen (`FirebaseAuth.sendPasswordResetEmail`).
5. **Load Failure**: If initial profile load fails, show a message and do not overwrite existing data.
6. **Expanded Verification**:
   - Turned-off Favorite interest is not shown or preselected in Home.
   - Changing a duration changes the time filter in Home.
   - Logging in with another account after logout shows no data from the previous one, and Back does not return to the app.
   - Saving offline does not crash and reverts the change.
   - Layout is fully visible with 3-button and gesture navigation, and `assembleDebug` builds successfully.

## Proposed Changes

### [Itinerary Manager]
- **`ItineraryManager.java` [MODIFY]**: Add `clear()` method to reset active itinerary state on logout.

### [Profile UI & Repository]
- **`fragment_profile.xml` [NEW]**: Scrollable profile layout with window insets and purple MVP theme (`#281848` / `#D9D2FF`, Manrope fonts).
- **`ProfileFragment.java` [MODIFY]**: Implements Account section, Interests Visibility switches with 6-minimum rule, Activity Durations configuration, loading states, and error handling.
- **`HomeFragment.java` [MODIFY]**: Update category filtering by `hiddenInterests`, initial preselection logic, and safe `onResume()` reloading of hidden interests and durations without wiping active selections or results.
