package com.naomi.curiopath.itinerary;

import com.naomi.curiopath.home.Place;

import java.util.List;

public class Itinerary {
    private String id;
    private String name;
    private List<Place> places;
    private double totalMinCost;
    private double totalMaxCost;
    private int totalTimeMinutes;
    private long savedAt;

    public Itinerary() {
    }

    public Itinerary(String id, String name, List<Place> places, double totalMinCost, double totalMaxCost, int totalTimeMinutes, long savedAt) {
        this.id = id;
        this.name = name;
        this.places = places;
        this.totalMinCost = totalMinCost;
        this.totalMaxCost = totalMaxCost;
        this.totalTimeMinutes = totalTimeMinutes;
        this.savedAt = savedAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<Place> getPlaces() { return places; }
    public void setPlaces(List<Place> places) { this.places = places; }
    public double getTotalMinCost() { return totalMinCost; }
    public void setTotalMinCost(double totalMinCost) { this.totalMinCost = totalMinCost; }
    public double getTotalMaxCost() { return totalMaxCost; }
    public void setTotalMaxCost(double totalMaxCost) { this.totalMaxCost = totalMaxCost; }
    public int getTotalTimeMinutes() { return totalTimeMinutes; }
    public void setTotalTimeMinutes(int totalTimeMinutes) { this.totalTimeMinutes = totalTimeMinutes; }
    public long getSavedAt() { return savedAt; }
    public void setSavedAt(long savedAt) { this.savedAt = savedAt; }
}
