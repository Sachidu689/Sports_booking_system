package com.sportsbooking.entity;

/**
 * Identifies which concrete {@link Booking} subtype a request/response refers to.
 * This is used only at the DTO/API boundary to decide which subclass to construct -
 * it is never used to decide status transitions (see {@link Booking#nextValidStates()}).
 */
public enum BookingType {
    EQUIPMENT,
    PLAYGROUND
}
