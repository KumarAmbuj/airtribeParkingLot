package com.smartparking.model;

import com.smartparking.model.enums.SpotStatus;
import com.smartparking.model.enums.SpotType;

/**
 * Represents a single parking spot in the parking lot.
 * Each spot has a unique ID, a floor number, a size type, and a status.
 */
public class ParkingSpot {

    private final String spotId;
    private final int floorNumber;
    private final SpotType spotType;
    private SpotStatus status;
    private Vehicle parkedVehicle;

    public ParkingSpot(String spotId, int floorNumber, SpotType spotType) {
        if (spotId == null || spotId.isBlank()) {
            throw new IllegalArgumentException("Spot ID cannot be null or empty.");
        }
        if (floorNumber < 0) {
            throw new IllegalArgumentException("Floor number cannot be negative.");
        }
        if (spotType == null) {
            throw new IllegalArgumentException("Spot type cannot be null.");
        }
        this.spotId = spotId;
        this.floorNumber = floorNumber;
        this.spotType = spotType;
        this.status = SpotStatus.AVAILABLE;
        this.parkedVehicle = null;
    }

    // ─── Getters ────────────────────────────────────────────────

    public String getSpotId() {
        return spotId;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public SpotType getSpotType() {
        return spotType;
    }

    public SpotStatus getStatus() {
        return status;
    }

    public Vehicle getParkedVehicle() {
        return parkedVehicle;
    }

    // ─── State Management ───────────────────────────────────────

    /**
     * Parks a vehicle in this spot.
     * @throws IllegalStateException if the spot is not available
     */
    public void parkVehicle(Vehicle vehicle) {
        if (this.status != SpotStatus.AVAILABLE) {
            throw new IllegalStateException(
                    "Spot " + spotId + " is not available. Current status: " + status.getDisplayName());
        }
        this.parkedVehicle = vehicle;
        this.status = SpotStatus.OCCUPIED;
    }

    /**
     * Removes the vehicle from this spot and makes it available again.
     * @throws IllegalStateException if no vehicle is parked here
     */
    public void removeVehicle() {
        if (this.status != SpotStatus.OCCUPIED || this.parkedVehicle == null) {
            throw new IllegalStateException(
                    "No vehicle is parked at spot " + spotId);
        }
        this.parkedVehicle = null;
        this.status = SpotStatus.AVAILABLE;
    }

    /**
     * Checks if this spot is currently available for parking.
     */
    public boolean isAvailable() {
        return this.status == SpotStatus.AVAILABLE;
    }

    @Override
    public String toString() {
        String vehicleInfo = (parkedVehicle != null) ? parkedVehicle.getLicensePlate() : "Empty";
        return String.format("ParkingSpot[id=%s, floor=%d, type=%s, status=%s, vehicle=%s]",
                spotId, floorNumber, spotType.getDisplayName(), status.getDisplayName(), vehicleInfo);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ParkingSpot other = (ParkingSpot) obj;
        return spotId.equals(other.spotId);
    }

    @Override
    public int hashCode() {
        return spotId.hashCode();
    }
}
