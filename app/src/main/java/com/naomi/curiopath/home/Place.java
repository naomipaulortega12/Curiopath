package com.naomi.curiopath.home;

import java.util.Objects;

/**
 * Model class representing a recommended place in the Curiopath application (Chicago MVP).
 */
public class Place {

    private final String id;
    private final String name;
    private final String description;
    private final String category;
    private final double minCost;
    private final double maxCost;
    private final boolean isEstimated;
    private final String currencyCode;
    private final int estimatedDurationMinutes;
    private final double latitude;
    private final double longitude;

    public Place(String id, String name, String description, String category,
                 double minCost, double maxCost, boolean isEstimated, String currencyCode,
                 int estimatedDurationMinutes, double latitude, double longitude) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.minCost = minCost;
        this.maxCost = maxCost;
        this.isEstimated = isEstimated;
        this.currencyCode = (currencyCode != null && !currencyCode.trim().isEmpty()) ? currencyCode : "USD";
        this.estimatedDurationMinutes = estimatedDurationMinutes;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public double getMinCost() { return minCost; }
    public double getMaxCost() { return maxCost; }
    public boolean isEstimated() { return isEstimated; }
    public String getCurrencyCode() { return currencyCode; }
    public int getEstimatedDurationMinutes() { return estimatedDurationMinutes; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Place place = (Place) o;
        return Objects.equals(id, place.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
