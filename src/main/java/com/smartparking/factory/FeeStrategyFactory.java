package com.smartparking.factory;

import com.smartparking.model.enums.VehicleType;
import com.smartparking.strategy.fee.BusFeeStrategy;
import com.smartparking.strategy.fee.CarFeeStrategy;
import com.smartparking.strategy.fee.FeeCalculationStrategy;
import com.smartparking.strategy.fee.MotorcycleFeeStrategy;

import java.util.EnumMap;
import java.util.Map;

/**
 * Factory class that provides the correct FeeCalculationStrategy
 * based on the VehicleType.
 * 
 * Uses an EnumMap for O(1) lookup and caches strategy instances
 * to avoid creating new objects on every call (Flyweight-ish).
 * 
 * Open/Closed Principle: To add a new vehicle type's pricing,
 * just create a new strategy class and register it here.
 */
public class FeeStrategyFactory {

    private final Map<VehicleType, FeeCalculationStrategy> strategyMap;

    public FeeStrategyFactory() {
        this.strategyMap = new EnumMap<>(VehicleType.class);
        // Register default strategies
        strategyMap.put(VehicleType.MOTORCYCLE, new MotorcycleFeeStrategy());
        strategyMap.put(VehicleType.CAR, new CarFeeStrategy());
        strategyMap.put(VehicleType.BUS, new BusFeeStrategy());
    }

    /**
     * Returns the fee calculation strategy for the given vehicle type.
     *
     * @param vehicleType the type of vehicle
     * @return the matching FeeCalculationStrategy
     * @throws IllegalArgumentException if no strategy is registered for the type
     */
    public FeeCalculationStrategy getStrategy(VehicleType vehicleType) {
        FeeCalculationStrategy strategy = strategyMap.get(vehicleType);
        if (strategy == null) {
            throw new IllegalArgumentException(
                    "No fee strategy registered for vehicle type: " + vehicleType);
        }
        return strategy;
    }

    /**
     * Registers a custom fee strategy for a vehicle type.
     * Allows runtime extension without modifying existing code.
     */
    public void registerStrategy(VehicleType vehicleType, FeeCalculationStrategy strategy) {
        strategyMap.put(vehicleType, strategy);
    }
}
