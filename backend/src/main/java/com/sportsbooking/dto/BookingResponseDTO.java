package com.sportsbooking.dto;

import com.sportsbooking.entity.BookingStatus;
import com.sportsbooking.entity.BookingType;
import com.sportsbooking.entity.PaymentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Unified outgoing representation of any {@link com.sportsbooking.entity.Booking}.
 * Fields that do not apply to a given {@code bookingType} are simply left {@code null}.
 */
public class BookingResponseDTO {

    private Long id;
    private BookingType bookingType;
    private String customerName;
    private String customerContact;
    private LocalDateTime bookingDate;
    private PaymentStatus paymentStatus;
    private BookingStatus status;
    private LocalDateTime createdAt;

    // Equipment Rental fields
    private String equipmentType;
    private Integer quantity;
    private Double securityDeposit;
    private LocalDate expectedReturnDate;

    // Playground Booking fields
    private String courtType;
    private String timeSlot;
    private Double durationHours;
    private Double lightingCharges;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDateTime bookingDate) {
        this.bookingDate = bookingDate;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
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
