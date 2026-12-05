package com.naomi.curiopath.api.model;

public class Circle {
    private LatLngDto center;
    private double radius;

    public Circle() {
    }

    public Circle(LatLngDto center, double radius) {
        this.center = center;
        this.radius = radius;
    }

    public LatLngDto getCenter() {
        return center;
    }

    public void setCenter(LatLngDto center) {
        this.center = center;
    }

    public double getRadius() {
        return radius;
    }

    public void setRadius(double radius) {
        this.radius = radius;
    }
}
