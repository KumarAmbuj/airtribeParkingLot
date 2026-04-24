package com.smartparking.strategy.fee;

import com.smartparking.model.ParkingTicket;

/**
 * Fee calculation strategy for Motorcycles.
 * Rate: ₹20 per hour, minimum charge ₹20.
 */
public class MotorcycleFeeStrategy implements FeeCalculationStrategy {

    private static final double HOURLY_RATE = 20.0;
    private static final double MINIMUM_CHARGE = 20.0;

    @Override
    public double calculateFee(ParkingTicket ticket) {
        long hours = ticket.getParkingDurationInHours();
        double totalFee = hours * HOURLY_RATE;
        return Math.max(totalFee, MINIMUM_CHARGE);
    }

    @Override
    public double getHourlyRate() {
        return HOURLY_RATE;
    }

    @Override
    public String getStrategyName() {
        return "Motorcycle Fee Strategy (₹" + HOURLY_RATE + "/hr)";
    }
}
