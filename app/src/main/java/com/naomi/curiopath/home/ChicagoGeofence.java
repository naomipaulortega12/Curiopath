package com.naomi.curiopath.home;

/**
 * Utility to validate if geographic coordinates are within the Chicago pilot area (Loop and surroundings).
 * Pilot boundaries for Chicago:
 * - Latitude: approx 41.65 to 42.05 N
 * - Longitude: approx -87.85 to -87.50 W
 */
public class ChicagoGeofence {

    private static final double MIN_LAT = 41.65;
    private static final double MAX_LAT = 42.05;
    private static final double MIN_LNG = -87.85;
    private static final double MAX_LNG = -87.50;

    public static boolean isWithinChicago(double lat, double lng) {
        if (Double.isNaN(lat) || Double.isNaN(lng)) {
            return false;
        }
        return lat >= MIN_LAT && lat <= MAX_LAT && lng >= MIN_LNG && lng <= MAX_LNG;
    }
}
