package com.example.bikeshop.model;

/** Bike categories from SIW1. Fixed gear bikes are sport-only (not Rentable in the old UML). */
public enum BikeType {
    MOUNTAIN("Mountain bike", true),
    ROAD("Road bike", true),
    KIDS("Kids bike", true),
    FIXED("Fixed gear bike", false);

    private final String displayName;
    private final boolean rentable;

    BikeType(String displayName, boolean rentable) {
        this.displayName = displayName;
        this.rentable = rentable;
    }

    public String getDisplayName() { return displayName; }

    public boolean isRentable() { return rentable; }
}
