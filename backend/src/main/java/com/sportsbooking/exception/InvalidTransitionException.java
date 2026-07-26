package com.sportsbooking.exception;

/**
 * Thrown when a caller attempts to move a {@link com.sportsbooking.entity.Booking}
 * to a status that is not a legal next state, as decided by the booking's own
 * polymorphic {@code nextValidStates()} implementation.
 */
public class InvalidTransitionException extends RuntimeException {

    public InvalidTransitionException(String message) {
        super(message);
    }
}
