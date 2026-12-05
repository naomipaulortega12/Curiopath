package com.naomi.curiopath.api.model;

import java.util.List;

public class NearbySearchResponse {
    private List<PlaceDto> places;

    public NearbySearchResponse() {
    }

    public NearbySearchResponse(List<PlaceDto> places) {
        this.places = places;
    }

    public List<PlaceDto> getPlaces() {
        return places;
    }

    public void setPlaces(List<PlaceDto> places) {
        this.places = places;
    }
}
