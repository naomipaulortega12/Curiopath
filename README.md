# Curiopath

**Discover places your way.**

Curiopath is a native Android app that helps users discover places and activities based on their interests, budget and available time. Instead of showing only popular places nearby, it builds recommendations and itineraries that fit the user's mood for the day.

Developed for *Basic Mobile Programming* (Mobile Systems Engineering, Dankook University) by Paul Ortega Naomi Astrid, Fall 2026.

## Minimum Viable Product

The MVP is limited to **Chicago, Illinois** (the Loop and surrounding areas). If the user's location is outside the supported area, the app shows *"Curiopath is not available in your area yet"*. If the device location is unavailable, the app uses the center of the Loop (41.8781, -87.6298).

Costs and visit times are **estimates**.

## Features

- **User accounts:** register, login and password reset by email (Firebase Authentication).
- **Onboarding:** choose at least 3 interests out of 12 categories and set how long you usually spend on each one. Shown only once.
- **Place recommendations:** the "What are you in the mood for today?" form (interests, budget in USD, available time). Places come from Google Places API (New), with one search per selected interest (up to four per search), and are filtered by estimated cost and visit time.
- **Cost estimation:** Google price range, or Google price level applied to the category range, or the default Chicago range of the category. Estimated costs are labeled "Estimated".
- **Favorites:** save places with a heart button (Cloud Firestore).
- **Itinerary:** add, reorder and remove places, see the estimated total cost range and time, get a budget warning, save, rename and delete itineraries, and open the route in Google Maps (up to 9 intermediate stops).
- **Profile:** change name, send a password reset email, turn interests on or off (at least 6 stay visible), edit visit durations, and log out.

## Tech stack

| Area | Technology |
|---|---|
| Language | Java, XML layouts |
| SDK | minSdk 29, targetSdk 37, compileSdk 37 |
| Auth and database | Firebase Authentication, Cloud Firestore (Firebase BoM 35.2.0) |
| Places data | Google Places API (New), `places:searchNearby`, through Retrofit 2.11.0 + Gson |
| Location | Google Play Services Location |
| UI | Material Components, RecyclerView, Bottom Navigation |
| Secrets | Secrets Gradle Plugin (reads `local.properties`) |

## Project structure

```
com.naomi.curiopath
├── MainActivity            Bottom navigation host (Home, Favorites, Itinerary, Profile)
├── auth                    Login, Register
├── onboarding              Onboarding (2 steps) and adapters
├── home                    HomeFragment, Place, PlaceAdapter, ChicagoGeofence
├── api                     PlacesRepository, CategoryMapper, Retrofit client and service
│   └── model               Request and response DTOs for Google Places
├── favorites               FavoritesFragment, FavoritesRepository
├── itinerary               ItineraryFragment, ItineraryManager, ItineraryRepository,
│                           Itinerary, DistanceCalculator
├── profile                 ProfileFragment and adapters
└── model                   CategoryConstants, InterestCatalog, Interest
```

### Firestore structure

```
users/{uid}
  name, email, onboardingCompleted, interests, hiddenInterests, activityDurations
  favorites/{placeId}
    placeId, name, categoryKey, minCost, maxCost, estimated, visitMinutes, lat, lng, savedAt
  itineraries/{itineraryId}
    id, name, places[], totalMinCost, totalMaxCost, totalTimeMinutes, savedAt
```

## How to run the project

The repository does **not** include the API key or the Firebase configuration file, so you need to add your own.

### 1. Requirements

- Android Studio (recent version) with an emulator or a physical device (Android 10 / API 29 or higher).
- A Google account.

### 2. Firebase

1. Create a project in the [Firebase Console](https://console.firebase.google.com/).
2. Add an Android app with the package name `com.naomi.curiopath`.
3. Download `google-services.json` and place it in the `app/` folder. [If the file is provided with the submission, copy it to `app/`.]
4. Enable **Authentication > Sign-in method > Email/Password**.
5. Create a **Cloud Firestore** database and publish these security rules:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{uid}/{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == uid;
    }
  }
}
```

### 3. Google Places API key

1. In [Google Cloud Console](https://console.cloud.google.com/), enable **Places API (New)** and billing for your project. The free monthly usage should be enough for testing.
2. Create an API key. It is recommended to restrict it to Android apps (package `com.naomi.curiopath` and the SHA-1 of your debug keystore) and to Places API only.
3. Create or edit the `local.properties` file in the project root and add:

```
PLACES_API_KEY=your_api_key_here
```

`local.properties` is listed in `.gitignore`, so the key is never committed.

### 4. Build and run

1. Sync Gradle and run the app.
2. In the emulator, open **Extended controls > Location** and set a point in Chicago, for example **41.8826, -87.6226** (Millennium Park). Press **Set Location**.
3. Register an account, complete Onboarding and search for places in Home.

To test the out-of-area message, set the emulator location outside Chicago (for example 37.4220, -122.0841).

## Usage notes

- Each search uses one Places API request per selected interest (maximum four interests per search).
- Visit durations and costs are estimates based on category defaults and the user's own preferences.
- Walking time between places is estimated from straight-line distance (about 5 minutes per 400 m). Real times can be seen in Google Maps.

## Known limitations

- Only Chicago is supported.
- Costs and visit times are estimates, since Google Places does not provide complete price data or visit durations.
- Saved favorites do not store the Google rating or opening status, so they show the category description.
- The itinerary route is opened in Google Maps and is not drawn inside the app.

## AI tools used

- **Claude (Anthropic):** planning, advice, implementation plan review, prompt writing and report writing support.
- **Gemini in Android Studio:** code generation from reviewed implementation plans.
- **Canva:** logo and Login screen design.

The app idea, design, screens and architecture were defined by the developers, who reviewed and tested every implementation step.