package com.smartparking.exception;

/**
 * Thrown when a ticket ID is invalid or has already been used.
 */
public class InvalidTicketException extends RuntimeException {

    public InvalidTicketException(String message) {
        super(message);
    }
}
