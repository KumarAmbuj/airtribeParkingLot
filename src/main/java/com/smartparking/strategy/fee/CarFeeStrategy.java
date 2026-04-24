package com.smartparking.strategy.fee;

import com.smartparking.model.ParkingTicket;

/**
 * Fee calculation strategy for Cars.
 * Rate: ₹40 per hour, minimum charge ₹40.
 */
public class CarFeeStrategy implements FeeCalculationStrategy {

    private static final double HOURLY_RATE = 40.0;
    private static final double MINIMUM_CHARGE = 40.0;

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
        return "Car Fee Strategy (₹" + HOURLY_RATE + "/hr)";
    }
}
