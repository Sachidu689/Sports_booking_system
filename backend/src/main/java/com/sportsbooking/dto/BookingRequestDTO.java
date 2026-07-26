package com.sportsbooking.dto;

import com.sportsbooking.entity.BookingType;
import com.sportsbooking.entity.PaymentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Incoming payload for creating (POST) or updating (PUT) a booking.
 *
 * A single DTO is used for both booking types to keep the REST surface simple;
 * {@code bookingType} tells the service layer which concrete {@link com.sportsbooking.entity.Booking}
 * subclass to build/update, and only the fields relevant to that type need be supplied.
 */
public class BookingRequestDTO {

    @NotNull(message = "bookingType is required (EQUIPMENT or PLAYGROUND)")
    private BookingType bookingType;

    @NotBlank(message = "customerName is required")
    private String customerName;

    @NotBlank(message = "customerContact is required")
    private String customerContact;

    private PaymentStatus paymentStatus;

    // ---- Equipment Rental fields ----
    private String equipmentType;
    private Integer quantity;
    private Double securityDeposit;
    private LocalDate expectedReturnDate;

    // ---- Playground Booking fields ----
    private String courtType;
    private String timeSlot;
    private Double durationHours;
    private Double lightingCharges;

    public BookingType getBookingType() {
        return bookingType;
    }

    public void setBookingType(BookingType bookingType) {
        this.bookingType = bookingType;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerContact() {
        return customerContact;
    }

    public void setCustomerContact(String customerContact) {
        this.customerContact = customerContact;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getEquipmentType() {
        return equipmentType;
    }

    public void setEquipmentType(String equipmentType) {
        this.equipmentType = equipmentType;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Double getSecurityDeposit() {
        return securityDeposit;
    }

    public void setSecurityDeposit(Double securityDeposit) {
        this.securityDeposit = securityDeposit;
    }

    public LocalDate getExpectedReturnDate() {
        return expectedReturnDate;
    }

    public void setExpectedReturnDate(LocalDate expectedReturnDate) {
        this.expectedReturnDate = expectedReturnDate;
    }

    public String getCourtType() {
        return courtType;
    }

    public void setCourtType(String courtType) {
        this.courtType = courtType;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public Double getDurationHours() {
        return durationHours;
    }

    public void setDurationHours(Double durationHours) {
        this.durationHours = durationHours;
    }

    public Double getLightingCharges() {
        return lightingCharges;
    }

    public void setLightingCharges(Double lightingCharges) {
        this.lightingCharges = lightingCharges;
    }
}
