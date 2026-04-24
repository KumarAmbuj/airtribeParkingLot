package com.smartparking.exception;

/**
 * Thrown when a vehicle cannot be found in the parking lot
 * (e.g., during checkout with a license plate that isn't parked).
 */
public class VehicleNotFoundException extends RuntimeException {

    public VehicleNotFoundException(String message) {
        super(message);
    }
}
