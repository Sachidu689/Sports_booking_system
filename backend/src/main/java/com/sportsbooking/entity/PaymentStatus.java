package com.sportsbooking.entity;

/**
 * Payment status attached to every {@link Booking}, independent of its lifecycle status.
 */
public enum PaymentStatus {
    PENDING,
    PARTIALLY_PAID,
    PAID,
    REFUNDED
}
