package com.sportsbooking.entity;

/**
 * Union of every status that any concrete {@link Booking} subtype can be in.
 *
 * Each subclass only ever moves through its own subset of these values -
 * {@link EquipmentRental} uses RESERVED -> PICKED_UP -> RETURNED_INSPECTED -> CLOSED (or CANCELLED),
 * {@link PlaygroundBooking} uses RESERVED -> CONFIRMED -> IN_PROGRESS -> COMPLETED (or CANCELLED).
 *
 * Which transitions are legal for a given booking is decided polymorphically by
 * {@link Booking#nextValidStates()}, never by inspecting the concrete type of the booking.
 */
public enum BookingStatus {
    RESERVED,
    PICKED_UP,
    RETURNED_INSPECTED,
    CLOSED,
    CONFIRMED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}
