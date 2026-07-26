package com.sportsbooking.exception;

/**
 * Thrown when a booking request fails a business validation rule
 * (e.g. missing type-specific fields, unknown booking type).
 */
public class BookingValidationException extends RuntimeException {

    public BookingValidationException(String message) {
        super(message);
    }
}
