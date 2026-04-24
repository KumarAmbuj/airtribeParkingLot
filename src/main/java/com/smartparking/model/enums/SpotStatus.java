package com.smartparking.model.enums;

/**
 * Represents the current status of a parking spot.
 */
public enum SpotStatus {
    AVAILABLE("Available"),
    OCCUPIED("Occupied"),
    OUT_OF_SERVICE("Out of Service");

    private final String displayName;

    SpotStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
