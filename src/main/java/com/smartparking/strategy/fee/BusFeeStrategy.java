package com.smartparking.strategy.fee;

import com.smartparking.model.ParkingTicket;

/**
 * Fee calculation strategy for Buses.
 * Rate: ₹100 per hour, minimum charge ₹100.
 */
public class BusFeeStrategy implements FeeCalculationStrategy {

    private static final double HOURLY_RATE = 100.0;
    private static final double MINIMUM_CHARGE = 100.0;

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
        return "Bus Fee Strategy (₹" + HOURLY_RATE + "/hr)";
    }
}
