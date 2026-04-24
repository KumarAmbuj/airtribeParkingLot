package com.smartparking.strategy.allocation;

import com.smartparking.model.ParkingSpot;
import com.smartparking.model.enums.VehicleType;

import java.util.List;
import java.util.Optional;

/**
 * Strategy interface for parking spot allocation.
 * 
 * Follows the Strategy Pattern — different allocation algorithms
 * (nearest available, floor-preference, etc.) can be plugged in
 * without changing the service layer.
 */
public interface SpotAllocationStrategy {

    /**
     * Finds the best available parking spot for the given vehicle type.
     *
     * @param spots       the list of all parking spots in the lot
     * @param vehicleType the type of vehicle requesting a spot
     * @return an Optional containing the best spot, or empty if none available
     */
    Optional<ParkingSpot> findAvailableSpot(List<ParkingSpot> spots, VehicleType vehicleType);

    /**
     * Returns a display-friendly name for this allocation strategy.
     */
    String getStrategyName();
}
