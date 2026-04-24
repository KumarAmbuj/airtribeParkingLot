package com.smartparking.strategy.fee;

import com.smartparking.model.ParkingTicket;

public interface FeeCalculationStrategy {

    /**
     * Calculates the parking fee for the given ticket.
     *
     * @param ticket the parking ticket with entry/exit info
     * @return the calculated fee amount
     */
    double calculateFee(ParkingTicket ticket);

    /**
     * Returns the hourly rate used by this strategy.
     */
    double getHourlyRate();

    /**
     * Returns a display-friendly name for this strategy.
     */
    String getStrategyName();
}
