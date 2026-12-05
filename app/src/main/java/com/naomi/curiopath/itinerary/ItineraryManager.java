package com.naomi.curiopath.itinerary;

import com.naomi.curiopath.home.Place;

import java.util.ArrayList;
import java.util.List;

public class ItineraryManager {
    private static final ItineraryManager INSTANCE = new ItineraryManager();

    private final List<Place> currentPlaces = new ArrayList<>();
    private double currentBudget = 50.0;
    private OnItineraryChangedListener listener;

    public interface OnItineraryChangedListener {
        void onItineraryChanged();
    }

    public static ItineraryManager getInstance() {
        return INSTANCE;
    }

    public void setListener(OnItineraryChangedListener listener) {
        this.listener = listener;
    }

    public List<Place> getCurrentPlaces() {
        return new ArrayList<>(currentPlaces);
    }

    public void setCurrentPlaces(List<Place> places) {
        currentPlaces.clear();
        if (places != null) {
            currentPlaces.addAll(places);
        }
        notifyChanged();
    }

    public boolean addPlace(Place place) {
        if (place == null) return false;
        for (Place p : currentPlaces) {
            if (p.getId().equals(place.getId())) {
                return false; // already exists
            }
        }
        currentPlaces.add(place);
        notifyChanged();
        return true;
    }

    public void removePlace(String placeId) {
        currentPlaces.removeIf(p -> p.getId().equals(placeId));
        notifyChanged();
    }

    public void movePlaceUp(int index) {
        if (index > 0 && index < currentPlaces.size()) {
            Place temp = currentPlaces.get(index);
            currentPlaces.set(index, currentPlaces.get(index - 1));
            currentPlaces.set(index - 1, temp);
            notifyChanged();
        }
    }

    public void movePlaceDown(int index) {
        if (index >= 0 && index < currentPlaces.size() - 1) {
            Place temp = currentPlaces.get(index);
            currentPlaces.set(index, currentPlaces.get(index + 1));
            currentPlaces.set(index + 1, temp);
            notifyChanged();
        }
    }

    public double getCurrentBudget() {
        return currentBudget;
    }

    public void setCurrentBudget(double budget) {
        this.currentBudget = budget;
        notifyChanged();
    }

    public void clear() {
        currentPlaces.clear();
        notifyChanged();
    }

    private void notifyChanged() {
        if (listener != null) {
            listener.onItineraryChanged();
        }
    }
}
