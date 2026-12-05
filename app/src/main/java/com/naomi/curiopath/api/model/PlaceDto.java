package com.naomi.curiopath.api.model;

import java.util.List;

public class PlaceDto {
    private String id;
    private LocalizedTextDto displayName;
    private String formattedAddress;
    private LocalizedTextDto editorialSummary;
    private String primaryType;
    private List<String> types;
    private LatLngDto location;
    private String priceLevel;
    private PriceRangeDto priceRange;
    private Double rating;
    private CurrentOpeningHoursDto currentOpeningHours;

    public PlaceDto() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalizedTextDto getDisplayName() {
        return displayName;
    }

    public void setDisplayName(LocalizedTextDto displayName) {
        this.displayName = displayName;
    }

    public String getFormattedAddress() {
        return formattedAddress;
    }

    public void setFormattedAddress(String formattedAddress) {
        this.formattedAddress = formattedAddress;
    }

    public LocalizedTextDto getEditorialSummary() {
        return editorialSummary;
    }

    public void setEditorialSummary(LocalizedTextDto editorialSummary) {
        this.editorialSummary = editorialSummary;
    }

    public String getPrimaryType() {
        return primaryType;
    }

    public void setPrimaryType(String primaryType) {
        this.primaryType = primaryType;
    }

    public List<String> getTypes() {
        return types;
    }

    public void setTypes(List<String> types) {
        this.types = types;
    }

    public LatLngDto getLocation() {
        return location;
    }

    public void setLocation(LatLngDto location) {
        this.location = location;
    }

    public String getPriceLevel() {
        return priceLevel;
    }

    public void setPriceLevel(String priceLevel) {
        this.priceLevel = priceLevel;
    }

    public PriceRangeDto getPriceRange() {
        return priceRange;
    }

    public void setPriceRange(PriceRangeDto priceRange) {
        this.priceRange = priceRange;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public CurrentOpeningHoursDto getCurrentOpeningHours() {
        return currentOpeningHours;
    }

    public void setCurrentOpeningHours(CurrentOpeningHoursDto currentOpeningHours) {
        this.currentOpeningHours = currentOpeningHours;
    }
}
