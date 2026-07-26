package com.sportsbooking.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Concrete {@link Booking} subtype for renting sports equipment.
 *
 * Lifecycle (own copy of {@link BookingStatus} values):
 * <pre>
 * RESERVED -&gt; PICKED_UP -&gt; RETURNED_INSPECTED -&gt; CLOSED
 *                                              (or CANCELLED from RESERVED/PICKED_UP)
 * </pre>
 */
@Entity
@DiscriminatorValue("EQUIPMENT")
public class EquipmentRental extends Booking {

    @Column(name = "equipment_type")
    private String equipmentType;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "security_deposit")
    private Double securityDeposit;

    @Column(name = "expected_return_date")
    private LocalDate expectedReturnDate;

    protected EquipmentRental() {
        // Required by JPA/Hibernate.
        super();
    }

    public EquipmentRental(String customerName, String customerContact, PaymentStatus paymentStatus,
                            String equipmentType, Integer quantity, Double securityDeposit,
                            LocalDate expectedReturnDate) {
        super(customerName, customerContact, paymentStatus);
        this.equipmentType = equipmentType;
        this.quantity = quantity;
        this.securityDeposit = securityDeposit;
        this.expectedReturnDate = expectedReturnDate;
    }

    /**
     * Equipment lifecycle transition rules. Overrides the abstract contract in
     * {@link Booking} - this is the polymorphic behaviour that
     * {@link Booking#transitionTo(BookingStatus)} relies on.
     */
    @Override
    public List<BookingStatus> nextValidStates() {
        switch (getStatus()) {
            case RESERVED:
                return List.of(BookingStatus.PICKED_UP, BookingStatus.CANCELLED);
            case PICKED_UP:
                return List.of(BookingStatus.RETURNED_INSPECTED, BookingStatus.CANCELLED);
            case RETURNED_INSPECTED:
                return List.of(BookingStatus.CLOSED);
            case CLOSED:
            case CANCELLED:
            default:
                return Collections.emptyList();
        }
    }

    @Override
    public BookingType getBookingType() {
        return BookingType.EQUIPMENT;
    }

    /** Updates the mutable rental-specific details (used by PUT /api/bookings/{id}). */
    public void updateDetails(String equipmentType, Integer quantity, Double securityDeposit,
                               LocalDate expectedReturnDate) {
        this.equipmentType = equipmentType;
        this.quantity = quantity;
        this.securityDeposit = securityDeposit;
        this.expectedReturnDate = expectedReturnDate;
    }

    public String getEquipmentType() {
        return equipmentType;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public Double getSecurityDeposit() {
        return securityDeposit;
    }

    public LocalDate getExpectedReturnDate() {
        return expectedReturnDate;
    }
}
