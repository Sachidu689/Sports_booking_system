package com.sportsbooking.util;

import com.sportsbooking.dto.BookingResponseDTO;
import com.sportsbooking.entity.Booking;
import com.sportsbooking.entity.EquipmentRental;
import com.sportsbooking.entity.PlaygroundBooking;
import org.springframework.stereotype.Component;

/**
 * Converts {@link Booking} entities into {@link BookingResponseDTO} objects for the API layer.
 *
 * Note on {@code instanceof}: the project's "no instanceof" rule applies specifically to
 * deciding STATUS TRANSITIONS (see {@link Booking#nextValidStates()} and
 * {@link Booking#transitionTo(com.sportsbooking.entity.BookingStatus)}, which never use it).
 * Here, pattern-matching {@code instanceof} is used purely to read subtype-specific fields
 * for serialization - a mapping/presentation concern, not a business decision - which keeps
 * the DTO layer out of the entity hierarchy.
 */
@Component
public class BookingMapper {

    public BookingResponseDTO toResponseDTO(Booking booking) {
        BookingResponseDTO dto = new BookingResponseDTO();
        dto.setId(booking.getId());
        dto.setBookingType(booking.getBookingType());
        dto.setCustomerName(booking.getCustomerName());
        dto.setCustomerContact(booking.getCustomerContact());
        dto.setBookingDate(booking.getBookingDate());
        dto.setPaymentStatus(booking.getPaymentStatus());
        dto.setStatus(booking.getStatus());
        dto.setCreatedAt(booking.getCreatedAt());

        if (booking instanceof EquipmentRental rental) {
            dto.setEquipmentType(rental.getEquipmentType());
            dto.setQuantity(rental.getQuantity());
            dto.setSecurityDeposit(rental.getSecurityDeposit());
            dto.setExpectedReturnDate(rental.getExpectedReturnDate());
        } else if (booking instanceof PlaygroundBooking playground) {
            dto.setCourtType(playground.getCourtType());
            dto.setTimeSlot(playground.getTimeSlot());
            dto.setDurationHours(playground.getDurationHours());
            dto.setLightingCharges(playground.getLightingCharges());
        }

        return dto;
    }
}
