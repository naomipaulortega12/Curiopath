package com.naomi.curiopath.api.model;

public class LocationRestriction {
    private Circle circle;

    public LocationRestriction() {
    }

    public LocationRestriction(Circle circle) {
        this.circle = circle;
    }

    public Circle getCircle() {
        return circle;
    }

    public void setCircle(Circle circle) {
        this.circle = circle;
    }
}
