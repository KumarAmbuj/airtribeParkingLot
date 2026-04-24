package com.smartparking.exception;

/**
 * Thrown when no available parking spot can be found
 * for a given vehicle type.
 */
public class ParkingFullException extends RuntimeException {

    public ParkingFullException(String message) {
        super(message);
    }
}
