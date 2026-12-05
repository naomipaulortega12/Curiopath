package com.naomi.curiopath.api.model;

import java.util.List;

public class NearbySearchRequest {
    private List<String> includedTypes;
    private int maxResultCount;
    private LocationRestriction locationRestriction;

    public NearbySearchRequest() {
    }

    public NearbySearchRequest(List<String> includedTypes, int maxResultCount, LocationRestriction locationRestriction) {
        this.includedTypes = includedTypes;
        this.maxResultCount = maxResultCount;
        this.locationRestriction = locationRestriction;
    }

    public List<String> getIncludedTypes() {
        return includedTypes;
    }

    public void setIncludedTypes(List<String> includedTypes) {
        this.includedTypes = includedTypes;
    }

    public int getMaxResultCount() {
        return maxResultCount;
    }

    public void setMaxResultCount(int maxResultCount) {
        this.maxResultCount = maxResultCount;
    }

    public LocationRestriction getLocationRestriction() {
        return locationRestriction;
    }

    public void setLocationRestriction(LocationRestriction locationRestriction) {
        this.locationRestriction = locationRestriction;
    }
}
