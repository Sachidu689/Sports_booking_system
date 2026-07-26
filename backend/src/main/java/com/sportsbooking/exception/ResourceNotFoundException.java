package com.sportsbooking.exception;

/**
 * Thrown when a requested {@link com.sportsbooking.entity.Booking} (or other resource)
 * cannot be found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
