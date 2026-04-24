package com.smartparking.service;

import com.smartparking.factory.FeeStrategyFactory;
import com.smartparking.model.ParkingTicket;
import com.smartparking.model.enums.VehicleType;
import com.smartparking.strategy.fee.FeeCalculationStrategy;

/**
 * Service responsible for calculating parking fees.
 * 
 * Single Responsibility: This class ONLY handles fee calculation.
 * It delegates actual computation to the appropriate strategy
 * obtained from the FeeStrategyFactory.
 * 
 * Dependency Inversion: Depends on the FeeCalculationStrategy interface,
 * not on concrete strategy implementations.
 */
public class FeeService {

    private final FeeStrategyFactory feeStrategyFactory;

    public FeeService(FeeStrategyFactory feeStrategyFactory) {
        this.feeStrategyFactory = feeStrategyFactory;
    }

    /**
     * Calculates and sets the fee on the given ticket.
     *
     * @param ticket the parking ticket (must have exit time recorded)
     * @return the calculated fee
     */
    public double calculateAndSetFee(ParkingTicket ticket) {
        VehicleType vehicleType = ticket.getVehicle().getVehicleType();
        FeeCalculationStrategy strategy = feeStrategyFactory.getStrategy(vehicleType);

        double fee = strategy.calculateFee(ticket);
        ticket.setFee(fee);

        System.out.println("  💰 Fee Strategy Used : " + strategy.getStrategyName());
        System.out.println("  💰 Duration          : " + ticket.getParkingDurationInHours() + " hour(s)");
        System.out.println("  💰 Total Fee         : ₹" + String.format("%.2f", fee));

        return fee;
    }
}
