# Walkthrough — Profile Tab & Home Integration (Chicago MVP)

## Changes Completed

### [Itinerary Manager]
- **`ItineraryManager.java`**: Added `clear()` method to reset active itinerary state on logout.

### [Profile UI & Adapters]
- **`fragment_profile.xml`**: Scrollable profile layout (`NestedScrollView`) with window insets and purple MVP theme (`#281848` / `#D9D2FF`, Manrope fonts).
- **`item_interest_visibility.xml` & `InterestVisibilityAdapter.java`**: Renders all 12 categories with visibility switches, marking Onboarding interests with a "Favorite" badge. Enforces the rule that **at least 6 interests must stay visible** (maximum 6 turned off), blocking the 7th with a Toast message.
- **`ProfileDurationAdapter.java`**: Renders all 12 categories with visit duration options (Default, 30m, 1h, 2h+).

### [Profile Fragment Logic]
- **`ProfileFragment.java`**:
  - **Account**: Read-only email, editable Name with Save button (trimming and rejecting empty names), password reset email sending (`FirebaseAuth.sendPasswordResetEmail`), and confirmation logout dialog clearing itinerary state, signing out, and returning to Login with cleared back stack.
  - **Interests Visibility**: Instantly saves `hiddenInterests` to Firestore on switch toggle.
  - **Activity Durations**: Saves all 12 category durations via single `set(data, SetOptions.merge())`.
  - **Loading State**: Displays loading progress indicator on start and handles errors gracefully without overwriting existing data.

### [Home Integration]
- **`HomeFragment.java`**:
  - Filters categories to hide any in `hiddenInterests`.
  - Applies initial preselection on first load (only onboarding interests that are not hidden).
  - Safely reloads `hiddenInterests` and `activityDurations` in `onResume()` without resetting user selections, budget, time, or search results, automatically removing any newly hidden interest from active selection.

## Verification Results

### Automated Build
- Executed `assembleDebug` — **Build finished successfully.**
