package com.naomi.curiopath.itinerary;

import com.naomi.curiopath.home.Place;

import java.util.List;

public class DistanceCalculator {

    public static double distanceMeters(double lat1, double lng1, double lat2, double lng2) {
        double earthRadius = 6371000; // meters
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadius * c;
    }

    public static int calculateWalkingTimeMinutes(List<Place> places) {
        if (places == null || places.size() < 2) {
            return 0;
        }

        double totalMeters = 0.0;
        for (int i = 0; i < places.size() - 1; i++) {
            Place p1 = places.get(i);
            Place p2 = places.get(i + 1);
            totalMeters += distanceMeters(p1.getLatitude(), p1.getLongitude(), p2.getLatitude(), p2.getLongitude());
        }

        // 5 minutes per 400 meters
        double walkingMinutes = (totalMeters / 400.0) * 5.0;
        return (int) Math.round(walkingMinutes);
    }
}
