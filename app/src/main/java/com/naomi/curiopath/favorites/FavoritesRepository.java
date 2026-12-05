package com.naomi.curiopath.favorites;

import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.naomi.curiopath.home.Place;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class FavoritesRepository {

    private static final String TAG = "CURIOPATH_FAV";

    public interface FavoritesCallback {
        void onFavoritesLoaded(Set<String> favoriteIds);
        void onError(String error);
    }

    public interface PlaceListCallback {
        void onPlacesLoaded(List<Place> places);
        void onError(String error);
    }

    public interface ActionCallback {
        void onSuccess();
        void onError(String error);
    }

    public static void loadFavoriteIds(FavoritesCallback callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            if (callback != null) callback.onFavoritesLoaded(new HashSet<>());
            return;
        }

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .collection("favorites")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    Set<String> ids = new HashSet<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        ids.add(doc.getId());
                    }
                    if (callback != null) callback.onFavoritesLoaded(ids);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to load favorite IDs: " + e);
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public static void loadFavoritePlaces(PlaceListCallback callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            if (callback != null) callback.onPlacesLoaded(new ArrayList<>());
            return;
        }

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .collection("favorites")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Place> places = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Place place = mapDocumentToPlace(doc);
                        if (place != null) {
                            places.add(place);
                        }
                    }
                    if (callback != null) callback.onPlacesLoaded(places);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to load favorite places: " + e);
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public static void addFavorite(Place place, ActionCallback callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || place == null) {
            if (callback != null) callback.onError("User not logged in or place is null");
            return;
        }

        Map<String, Object> favData = new HashMap<>();
        favData.put("placeId", place.getId());
        favData.put("name", place.getName());
        favData.put("categoryKey", place.getCategory());
        favData.put("minCost", place.getMinCost());
        favData.put("maxCost", place.getMaxCost());
        favData.put("estimated", place.isEstimated());
        favData.put("visitMinutes", place.getEstimatedDurationMinutes());
        favData.put("lat", place.getLatitude());
        favData.put("lng", place.getLongitude());
        favData.put("savedAt", System.currentTimeMillis());

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .collection("favorites")
                .document(place.getId())
                .set(favData, SetOptions.merge())
                .addOnSuccessListener(unused -> {
                    Log.d(TAG, "Added favorite: " + place.getId());
                    if (callback != null) callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to add favorite: " + e);
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public static void removeFavorite(String placeId, ActionCallback callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || placeId == null) {
            if (callback != null) callback.onError("User not logged in or placeId is null");
            return;
        }

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .collection("favorites")
                .document(placeId)
                .delete()
                .addOnSuccessListener(unused -> {
                    Log.d(TAG, "Removed favorite: " + placeId);
                    if (callback != null) callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to remove favorite: " + e);
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    private static Place mapDocumentToPlace(DocumentSnapshot doc) {
        try {
            String placeId = doc.getString("placeId");
            if (placeId == null) placeId = doc.getId();
            String name = doc.getString("name");
            String categoryKey = doc.getString("categoryKey");
            Double minCost = doc.getDouble("minCost");
            Double maxCost = doc.getDouble("maxCost");
            Boolean estimated = doc.getBoolean("estimated");
            Long visitMinutes = doc.getLong("visitMinutes");
            Double lat = doc.getDouble("lat");
            Double lng = doc.getDouble("lng");

            if (name == null) name = "Saved Place";
            if (categoryKey == null) categoryKey = "Activities";
            double min = minCost != null ? minCost : 0.0;
            double max = maxCost != null ? maxCost : min;
            boolean isEst = estimated != null ? estimated : true;
            int duration = visitMinutes != null ? visitMinutes.intValue() : 60;
            double latitude = lat != null ? lat : 41.8781;
            double longitude = lng != null ? lng : -87.6298;

            String description = "Saved favorite place";
            return new Place(placeId, name, description, categoryKey, min, max, isEst, "USD", duration, latitude, longitude);
        } catch (Exception e) {
            Log.e(TAG, "Error mapping favorite document: " + e);
            return null;
        }
    }
}
