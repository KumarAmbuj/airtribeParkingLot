package com.smartparking.strategy.allocation;

import com.smartparking.model.ParkingSpot;
import com.smartparking.model.enums.SpotType;
import com.smartparking.model.enums.VehicleType;

import java.util.List;
import java.util.Optional;

/**
 * Allocates the nearest available spot on the lowest floor
 * that matches the vehicle type.
 * 
 * Mapping:
 *   MOTORCYCLE → SMALL spot
 *   CAR        → MEDIUM spot
 *   BUS        → LARGE spot
 * 
 * Algorithm: Linear scan through spots (sorted by floor, then spot ID)
 * to find the first available match. This simulates "nearest to entrance"
 * allocation when spots are ordered by proximity.
 */
public class NearestAvailableStrategy implements SpotAllocationStrategy {

    @Override
    public Optional<ParkingSpot> findAvailableSpot(List<ParkingSpot> spots, VehicleType vehicleType) {
        SpotType requiredType = mapVehicleToSpot(vehicleType);

        return spots.stream()
                .filter(spot -> spot.getSpotType() == requiredType)
                .filter(ParkingSpot::isAvailable)
                .sorted((a, b) -> {
                    // Sort by floor first (lower floor = closer to entrance)
                    int floorCompare = Integer.compare(a.getFloorNumber(), b.getFloorNumber());
                    if (floorCompare != 0) return floorCompare;
                    // Then by spot ID (lexicographic order within same floor)
                    return a.getSpotId().compareTo(b.getSpotId());
                })
                .findFirst();
    }

    /**
     * Maps a vehicle type to its compatible parking spot type.
     */
    private SpotType mapVehicleToSpot(VehicleType vehicleType) {
        return switch (vehicleType) {
            case MOTORCYCLE -> SpotType.SMALL;
            case CAR -> SpotType.MEDIUM;
            case BUS -> SpotType.LARGE;
        };
    }

    @Override
    public String getStrategyName() {
        return "Nearest Available (Lowest Floor First)";
    }
}
