package com.smartparking.model.enums;

/**
 * Represents the type/size of a vehicle.
 * Each vehicle type maps to a compatible spot type.
 */
public enum VehicleType {
    MOTORCYCLE("Motorcycle"),
    CAR("Car"),
    BUS("Bus");

    private final String displayName;

    VehicleType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
