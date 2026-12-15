package com.naomi.curiopath.api;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.naomi.curiopath.BuildConfig;
import com.naomi.curiopath.api.model.Circle;
import com.naomi.curiopath.api.model.LatLngDto;
import com.naomi.curiopath.api.model.LocationRestriction;
import com.naomi.curiopath.api.model.NearbySearchRequest;
import com.naomi.curiopath.api.model.NearbySearchResponse;
import com.naomi.curiopath.api.model.PlaceDto;
import com.naomi.curiopath.home.ChicagoGeofence;
import com.naomi.curiopath.home.Place;
import com.naomi.curiopath.model.Interest;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PlacesRepository {

    private static final String TAG = "CURIOPATH_API";
    private static final int PER_CATEGORY_MAX_RESULTS = 10;
    private static final double SEARCH_RADIUS_METERS = 5000.0;

    public interface PlacesCallback {
        void onSuccess(List<Place> places);
        void onError(String errorMessage);
    }

    public static void fetchNearbyPlaces(Context context, double lat, double lng, List<Interest> selectedInterests, PlacesCallback callback) {
        // Pilot city check: Chicago area (Loop and surroundings)
        if (!ChicagoGeofence.isWithinChicago(lat, lng)) {
            Log.w(TAG, "Coordinates (" + lat + ", " + lng + ") are outside the Chicago pilot area.");
            if (callback != null) {
                callback.onError("Curiopath is not available in your area yet");
            }
            return;
        }

        // Fetch user activity durations from Firestore first, then execute search
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(user.getUid())
                    .get()
                    .addOnSuccessListener(doc -> {
                        Map<String, Integer> activityDurations = new HashMap<>();
                        if (doc.exists() && doc.contains("activityDurations")) {
                            Object rawObj = doc.get("activityDurations");
                            if (rawObj instanceof Map) {
                                Map<?, ?> rawMap = (Map<?, ?>) rawObj;
                                for (Map.Entry<?, ?> entry : rawMap.entrySet()) {
                                    if (entry.getKey() instanceof String && entry.getValue() instanceof Number) {
                                        activityDurations.put((String) entry.getKey(), ((Number) entry.getValue()).intValue());
                                    }
                                }
                            }
                        }
                        executePerCategorySearch(context, lat, lng, selectedInterests, activityDurations, callback);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to load activity durations: " + e.getMessage());
                        executePerCategorySearch(context, lat, lng, selectedInterests, null, callback);
                    });
        } else {
            executePerCategorySearch(context, lat, lng, selectedInterests, null, callback);
        }
    }

    private static void executePerCategorySearch(Context context, double lat, double lng, List<Interest> selectedInterests, Map<String, Integer> activityDurations, PlacesCallback callback) {
        String apiKey = BuildConfig.PLACES_API_KEY;

        if (apiKey == null || apiKey.trim().isEmpty()) {
            Log.w(TAG, "API Key is missing or empty.");
            if (callback != null) {
                callback.onError("Google Places API key is missing or invalid.");
            }
            return;
        }

        if (selectedInterests == null || selectedInterests.isEmpty()) {
            if (callback != null) {
                callback.onSuccess(new ArrayList<>());
            }
            return;
        }

        int totalCategories = selectedInterests.size();
        List<List<Place>> perCategoryPlaces = new ArrayList<>(Collections.nCopies(totalCategories, null));
        AtomicInteger completedCount = new AtomicInteger(0);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger networkErrorCount = new AtomicInteger(0);
        AtomicInteger httpErrorCount = new AtomicInteger(0);

        LatLngDto center = new LatLngDto(lat, lng);
        Circle circle = new Circle(center, SEARCH_RADIUS_METERS);
        LocationRestriction restriction = new LocationRestriction(circle);

        Handler mainHandler = new Handler(Looper.getMainLooper());

        for (int i = 0; i < totalCategories; i++) {
            final int index = i;
            Interest interest = selectedInterests.get(i);
            List<String> googleTypes = CategoryMapper.getGoogleTypesForInterest(interest);

            NearbySearchRequest request = new NearbySearchRequest(googleTypes, PER_CATEGORY_MAX_RESULTS, restriction);

            RetrofitClient.getApiService().searchNearby(apiKey, request).enqueue(new Callback<NearbySearchResponse>() {
                @Override
                public void onResponse(Call<NearbySearchResponse> call, Response<NearbySearchResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().getPlaces() != null) {
                        List<PlaceDto> dtos = response.body().getPlaces();
                        List<Place> placesForCategory = new ArrayList<>();
                        for (PlaceDto dto : dtos) {
                            Place place = CategoryMapper.mapDtoToPlace(dto, interest.getName(), activityDurations);
                            if (place != null) {
                                placesForCategory.add(place);
                            }
                        }
                        perCategoryPlaces.set(index, placesForCategory);
                        successCount.incrementAndGet();
                    } else {
                        Log.w(TAG, "Category search failed with HTTP code: " + response.code());
                        httpErrorCount.incrementAndGet();
                    }
                    checkCompletion();
                }

                @Override
                public void onFailure(Call<NearbySearchResponse> call, Throwable t) {
                    Log.e(TAG, "Category search network failure: " + t.getMessage());
                    if (t instanceof IOException) {
                        networkErrorCount.incrementAndGet();
                    } else {
                        httpErrorCount.incrementAndGet();
                    }
                    checkCompletion();
                }

                private void checkCompletion() {
                    if (completedCount.incrementAndGet() == totalCategories) {
                        mainHandler.post(() -> processResultsAndCallback());
                    }
                }

                private void processResultsAndCallback() {
                    int successes = successCount.get();
                    int networkErrs = networkErrorCount.get();

                    if (successes == 0) {
                        if (networkErrs > 0) {
                            if (callback != null) callback.onError("Could not load places. Check your connection and try again.");
                        } else {
                            if (callback != null) callback.onError("Places service is not available right now. Please try again later.");
                        }
                        return;
                    }

                    if (successes < totalCategories && context != null) {
                        Toast.makeText(context, "Some categories could not be loaded", Toast.LENGTH_SHORT).show();
                    }

                    List<Place> interleaved = interleaveAndDeduplicate(perCategoryPlaces);
                    if (callback != null) {
                        callback.onSuccess(interleaved);
                    }
                }
            });
        }
    }

    private static List<Place> interleaveAndDeduplicate(List<List<Place>> perCategoryPlaces) {
        List<Place> result = new ArrayList<>();
        Set<String> seenIds = new HashSet<>();

        int maxListSize = 0;
        for (List<Place> list : perCategoryPlaces) {
            if (list != null && list.size() > maxListSize) {
                maxListSize = list.size();
            }
        }

        for (int i = 0; i < maxListSize; i++) {
            for (List<Place> list : perCategoryPlaces) {
                if (list != null && i < list.size()) {
                    Place place = list.get(i);
                    if (place != null && !seenIds.contains(place.getId())) {
                        seenIds.add(place.getId());
                        result.add(place);
                    }
                }
            }
        }
        return result;
    }
}
