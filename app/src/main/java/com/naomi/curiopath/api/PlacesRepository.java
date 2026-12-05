package com.naomi.curiopath.api;

import android.content.Context;
import android.util.Log;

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
import com.naomi.curiopath.home.SampleData;
import com.naomi.curiopath.model.Interest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PlacesRepository {

    private static final String TAG = "CURIOPATH_API";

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
                        executeNearbySearch(lat, lng, selectedInterests, activityDurations, callback);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to load activity durations: " + e);
                        executeNearbySearch(lat, lng, selectedInterests, null, callback);
                    });
        } else {
            executeNearbySearch(lat, lng, selectedInterests, null, callback);
        }
    }

    private static void executeNearbySearch(double lat, double lng, List<Interest> selectedInterests, Map<String, Integer> activityDurations, PlacesCallback callback) {
        String apiKey = BuildConfig.PLACES_API_KEY;

        if (apiKey == null || apiKey.trim().isEmpty()) {
            Log.w(TAG, "API Key is empty or not configured. Using Chicago demo sample places.");
            if (callback != null) {
                callback.onSuccess(SampleData.getSamplePlaces());
            }
            return;
        }

        List<String> googleTypes = CategoryMapper.getGoogleTypesForInterests(selectedInterests);
        LatLngDto center = new LatLngDto(lat, lng);
        Circle circle = new Circle(center, 5000.0); // 5km search radius
        LocationRestriction restriction = new LocationRestriction(circle);

        NearbySearchRequest request = new NearbySearchRequest(googleTypes, 20, restriction);

        RetrofitClient.getApiService().searchNearby(apiKey, request).enqueue(new Callback<NearbySearchResponse>() {
            @Override
            public void onResponse(Call<NearbySearchResponse> call, Response<NearbySearchResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getPlaces() != null) {
                    List<PlaceDto> dtos = response.body().getPlaces();
                    List<Place> livePlaces = new ArrayList<>();
                    for (PlaceDto dto : dtos) {
                        Place place = CategoryMapper.mapDtoToPlace(dto, getFallbackCategory(selectedInterests), activityDurations);
                        if (place != null) {
                            livePlaces.add(place);
                        }
                    }

                    if (!livePlaces.isEmpty()) {
                        Log.d(TAG, "Successfully fetched " + livePlaces.size() + " live places from Google Places API.");
                        if (callback != null) callback.onSuccess(livePlaces);
                        return;
                    }
                }

                Log.w(TAG, "Google Places API response empty/failed (Code: " + response.code() + "). Using sample data.");
                if (callback != null) callback.onSuccess(SampleData.getSamplePlaces());
            }

            @Override
            public void onFailure(Call<NearbySearchResponse> call, Throwable t) {
                Log.e(TAG, "Google Places API call failed: " + t.getMessage() + ". Using sample data.");
                if (callback != null) callback.onSuccess(SampleData.getSamplePlaces());
            }
        });
    }

    private static String getFallbackCategory(List<Interest> selectedInterests) {
        if (selectedInterests != null && !selectedInterests.isEmpty() && selectedInterests.get(0) != null) {
            return selectedInterests.get(0).getName();
        }
        return "Activities";
    }
}
