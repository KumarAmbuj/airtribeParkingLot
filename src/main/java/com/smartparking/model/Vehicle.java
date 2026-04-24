package com.smartparking.model;

import com.smartparking.model.enums.VehicleType;

/**
 * Represents a vehicle entering the parking lot.
 * Immutable object — once created, vehicle details don't change.
 */
public class Vehicle {

    private final String licensePlate;
    private final VehicleType vehicleType;
    private final String ownerName;

    public Vehicle(String licensePlate, VehicleType vehicleType, String ownerName) {
        if (licensePlate == null || licensePlate.isBlank()) {
            throw new IllegalArgumentException("License plate cannot be null or empty.");
        }
        if (vehicleType == null) {
            throw new IllegalArgumentException("Vehicle type cannot be null.");
        }
        this.licensePlate = licensePlate.toUpperCase().trim();
        this.vehicleType = vehicleType;
        this.ownerName = (ownerName != null) ? ownerName.trim() : "Unknown";
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public String getOwnerName() {
        return ownerName;
    }

    @Override
    public String toString() {
        return String.format("Vehicle[plate=%s, type=%s, owner=%s]",
                licensePlate, vehicleType.getDisplayName(), ownerName);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Vehicle other = (Vehicle) obj;
        return licensePlate.equals(other.licensePlate);
    }

    @Override
    public int hashCode() {
        return licensePlate.hashCode();
    }
}
