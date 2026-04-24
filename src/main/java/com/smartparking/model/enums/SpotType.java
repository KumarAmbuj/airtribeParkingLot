package com.smartparking.model.enums;

/**
 * Represents the size category of a parking spot.
 * Each spot type can accommodate specific vehicle types:
 *   SMALL  → Motorcycle
 *   MEDIUM → Car
 *   LARGE  → Bus
 */
public enum SpotType {
    SMALL("Small"),
    MEDIUM("Medium"),
    LARGE("Large");

    private final String displayName;

    SpotType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
