package com.sportsbooking.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.util.Collections;
import java.util.List;

/**
 * Concrete {@link Booking} subtype for booking a playground/court.
 *
 * Lifecycle (own copy of {@link BookingStatus} values):
 * <pre>
 * RESERVED -&gt; CONFIRMED -&gt; IN_PROGRESS -&gt; COMPLETED
 *                                     (or CANCELLED from RESERVED/CONFIRMED)
 * </pre>
 */
@Entity
@DiscriminatorValue("PLAYGROUND")
public class PlaygroundBooking extends Booking {

    @Column(name = "court_type")
    private String courtType;

    @Column(name = "time_slot")
    private String timeSlot;

    @Column(name = "lighting_charges")
    private Double lightingCharges;

    @Column(name = "duration_hours")
    private Double durationHours;

    protected PlaygroundBooking() {
        // Required by JPA/Hibernate.
        super();
    }

    public PlaygroundBooking(String customerName, String customerContact, PaymentStatus paymentStatus,
                              String courtType, String timeSlot, Double durationHours,
                              Double lightingCharges) {
        super(customerName, customerContact, paymentStatus);
        this.courtType = courtType;
        this.timeSlot = timeSlot;
        this.durationHours = durationHours;
        this.lightingCharges = lightingCharges;
    }

    /**
     * Playground lifecycle transition rules. Overrides the abstract contract in
     * {@link Booking} - this is the polymorphic behaviour that
     * {@link Booking#transitionTo(BookingStatus)} relies on.
     */
    @Override
    public List<BookingStatus> nextValidStates() {
        switch (getStatus()) {
            case RESERVED:
                return List.of(BookingStatus.CONFIRMED, BookingStatus.CANCELLED);
            case CONFIRMED:
                return List.of(BookingStatus.IN_PROGRESS, BookingStatus.CANCELLED);
            case IN_PROGRESS:
                return List.of(BookingStatus.COMPLETED);
            case COMPLETED:
            case CANCELLED:
            default:
                return Collections.emptyList();
        }
    }

    @Override
    public BookingType getBookingType() {
        return BookingType.PLAYGROUND;
    }

    /** Updates the mutable booking-specific details (used by PUT /api/bookings/{id}). */
    public void updateDetails(String courtType, String timeSlot, Double durationHours,
                               Double lightingCharges) {
        this.courtType = courtType;
        this.timeSlot = timeSlot;
        this.durationHours = durationHours;
        this.lightingCharges = lightingCharges;
    }

    public String getCourtType() {
        return courtType;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public Double getLightingCharges() {
        return lightingCharges;
    }

    public Double getDurationHours() {
        return durationHours;
    }
}
