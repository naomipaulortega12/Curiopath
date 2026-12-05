package com.naomi.curiopath.itinerary;

import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.naomi.curiopath.home.Place;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ItineraryRepository {

    private static final String TAG = "CURIOPATH_ITIN_REPO";

    public interface ItineraryListCallback {
        void onItinerariesLoaded(List<Itinerary> itineraries);
        void onError(String error);
    }

    public interface ActionCallback {
        void onSuccess();
        void onError(String error);
    }

    public static void loadItineraries(ItineraryListCallback callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            if (callback != null) callback.onItinerariesLoaded(new ArrayList<>());
            return;
        }

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .collection("itineraries")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Itinerary> list = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Itinerary itin = mapDocumentToItinerary(doc);
                        if (itin != null) {
                            list.add(itin);
                        }
                    }
                    if (callback != null) callback.onItinerariesLoaded(list);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to load itineraries: " + e);
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public static void saveItinerary(String itineraryId, String name, List<Place> places, ActionCallback callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || places == null || places.isEmpty()) {
            if (callback != null) callback.onError("User not logged in or itinerary is empty");
            return;
        }

        String id = itineraryId != null && !itineraryId.trim().isEmpty() ? itineraryId : "itin_" + System.currentTimeMillis();
        long savedAt = System.currentTimeMillis();

        List<Map<String, Object>> placeMaps = new ArrayList<>();
        double totalMin = 0.0;
        double totalMax = 0.0;
        int totalVisitTime = 0;

        for (Place p : places) {
            Map<String, Object> pMap = new HashMap<>();
            pMap.put("placeId", p.getId());
            pMap.put("name", p.getName());
            pMap.put("categoryKey", p.getCategory());
            pMap.put("minCost", p.getMinCost());
            pMap.put("maxCost", p.getMaxCost());
            pMap.put("visitMinutes", p.getEstimatedDurationMinutes());
            pMap.put("lat", p.getLatitude());
            pMap.put("lng", p.getLongitude());
            placeMaps.add(pMap);

            totalMin += p.getMinCost();
            totalMax += p.getMaxCost();
            totalVisitTime += p.getEstimatedDurationMinutes();
        }

        int walkingTime = DistanceCalculator.calculateWalkingTimeMinutes(places);
        int totalTime = totalVisitTime + walkingTime;

        Map<String, Object> itinData = new HashMap<>();
        itinData.put("id", id);
        itinData.put("name", name != null && !name.trim().isEmpty() ? name : "My Itinerary");
        itinData.put("places", placeMaps);
        itinData.put("totalMinCost", totalMin);
        itinData.put("totalMaxCost", totalMax);
        itinData.put("totalTimeMinutes", totalTime);
        itinData.put("savedAt", savedAt);

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .collection("itineraries")
                .document(id)
                .set(itinData, SetOptions.merge())
                .addOnSuccessListener(unused -> {
                    Log.d(TAG, "Saved itinerary: " + id);
                    if (callback != null) callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save itinerary: " + e);
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public static void renameItinerary(String itineraryId, String newName, ActionCallback callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || itineraryId == null) {
            if (callback != null) callback.onError("User not logged in or ID is null");
            return;
        }

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .collection("itineraries")
                .document(itineraryId)
                .update("name", newName)
                .addOnSuccessListener(unused -> {
                    if (callback != null) callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public static void deleteItinerary(String itineraryId, ActionCallback callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || itineraryId == null) {
            if (callback != null) callback.onError("User not logged in or ID is null");
            return;
        }

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .collection("itineraries")
                .document(itineraryId)
                .delete()
                .addOnSuccessListener(unused -> {
                    if (callback != null) callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    private static Itinerary mapDocumentToItinerary(DocumentSnapshot doc) {
        try {
            String id = doc.getString("id");
            if (id == null) id = doc.getId();
            String name = doc.getString("name");
            if (name == null) name = "My Itinerary";
            Long savedAt = doc.getLong("savedAt");
            long time = savedAt != null ? savedAt : System.currentTimeMillis();

            List<Map<String, Object>> placeMaps = (List<Map<String, Object>>) doc.get("places");
            List<Place> places = new ArrayList<>();
            if (placeMaps != null) {
                for (Map<String, Object> pMap : placeMaps) {
                    String placeId = (String) pMap.get("placeId");
                    String pName = (String) pMap.get("name");
                    String catKey = (String) pMap.get("categoryKey");
                    Double minCost = (Double) pMap.get("minCost");
                    Double maxCost = (Double) pMap.get("maxCost");
                    Long visitMin = (Long) pMap.get("visitMinutes");
                    Double lat = (Double) pMap.get("lat");
                    Double lng = (Double) pMap.get("lng");

                    if (placeId == null) placeId = "place_" + System.currentTimeMillis();
                    if (pName == null) pName = "Place";
                    if (catKey == null) catKey = "Activities";
                    double min = minCost != null ? minCost : 0.0;
                    double max = maxCost != null ? maxCost : min;
                    int visit = visitMin != null ? visitMin.intValue() : 60;
                    double latitude = lat != null ? lat : 41.8781;
                    double longitude = lng != null ? lng : -87.6298;

                    places.add(new Place(placeId, pName, "Saved itinerary place", catKey, min, max, true, "USD", visit, latitude, longitude));
                }
            }

            // Recompute totals on load (cost range + visit time + walking time)
            double totalMin = 0.0;
            double totalMax = 0.0;
            int totalVisit = 0;
            for (Place p : places) {
                totalMin += p.getMinCost();
                totalMax += p.getMaxCost();
                totalVisit += p.getEstimatedDurationMinutes();
            }
            int walking = DistanceCalculator.calculateWalkingTimeMinutes(places);
            int totalTime = totalVisit + walking;

            return new Itinerary(id, name, places, totalMin, totalMax, totalTime, time);
        } catch (Exception e) {
            Log.e(TAG, "Error mapping itinerary document: " + e);
            return null;
        }
    }
}
