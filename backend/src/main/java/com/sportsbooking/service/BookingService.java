package com.sportsbooking.service;

import com.sportsbooking.dto.BookingRequestDTO;
import com.sportsbooking.dto.BookingResponseDTO;
import com.sportsbooking.entity.Booking;
import com.sportsbooking.entity.BookingStatus;
import com.sportsbooking.entity.EquipmentRental;
import com.sportsbooking.entity.PlaygroundBooking;
import com.sportsbooking.exception.BookingValidationException;
import com.sportsbooking.exception.ResourceNotFoundException;
import com.sportsbooking.repository.TrackerRepository;
import com.sportsbooking.util.BookingMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer responsible for all booking business logic: creation, updates,
 * cancellation, retrieval, filtering and status transitions.
 *
 * All status changes are delegated to the polymorphic {@link Booking#transitionTo(BookingStatus)}
 * / {@link Booking#nextValidStates()} methods - this class never inspects the concrete
 * type of a booking to decide whether a transition is legal.
 */
@Service
@Transactional
public class BookingService {

    private final TrackerRepository trackerRepository;
    private final BookingMapper bookingMapper;

    public BookingService(TrackerRepository trackerRepository, BookingMapper bookingMapper) {
        this.trackerRepository = trackerRepository;
        this.bookingMapper = bookingMapper;
    }

    /** Creates a new booking (EquipmentRental or PlaygroundBooking) from the incoming DTO. */
    public BookingResponseDTO createBooking(BookingRequestDTO request) {
        validateCreateRequest(request);

        Booking booking = switch (request.getBookingType()) {
            case EQUIPMENT -> new EquipmentRental(
                    request.getCustomerName(),
                    request.getCustomerContact(),
                    request.getPaymentStatus(),
                    request.getEquipmentType(),
                    request.getQuantity(),
                    request.getSecurityDeposit(),
                    request.getExpectedReturnDate()
            );
            case PLAYGROUND -> new PlaygroundBooking(
                    request.getCustomerName(),
                    request.getCustomerContact(),
                    request.getPaymentStatus(),
                    request.getCourtType(),
                    request.getTimeSlot(),
                    request.getDurationHours(),
                    request.getLightingCharges()
            );
        };

        Booking saved = trackerRepository.save(booking);
        return bookingMapper.toResponseDTO(saved);
    }

    /** Retrieves a single booking by id, mapped to its response DTO. */
    @Transactional(readOnly = true)
    public BookingResponseDTO getBooking(Long id) {
        return bookingMapper.toResponseDTO(findBookingOrThrow(id));
    }

    /** Retrieves every booking (both types) ordered by most recently created. */
    @Transactional(readOnly = true)
    public List<BookingResponseDTO> getAllBookings() {
        return trackerRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(bookingMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /** Retrieves only equipment rental bookings. */
    @Transactional(readOnly = true)
    public List<BookingResponseDTO> getEquipmentBookings() {
        return trackerRepository.findAllEquipmentRentals().stream()
                .map(bookingMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /** Retrieves only playground bookings. */
    @Transactional(readOnly = true)
    public List<BookingResponseDTO> getPlaygroundBookings() {
        return trackerRepository.findAllPlaygroundBookings().stream()
                .map(bookingMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Filters bookings by an optional status and/or booking type. Either parameter may be null,
     * in which case that filter is skipped.
     */
    @Transactional(readOnly = true)
    public List<BookingResponseDTO> filterBookings(BookingStatus status, String bookingType) {
        return trackerRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(b -> status == null || b.getStatus() == status)
                .filter(b -> bookingType == null || b.getBookingType().name().equalsIgnoreCase(bookingType))
                .map(bookingMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Returns the list of statuses this booking may legally transition to next.
     * Delegates entirely to the polymorphic {@link Booking#nextValidStates()}.
     */
    @Transactional(readOnly = true)
    public List<BookingStatus> getValidTransitions(Long id) {
        return findBookingOrThrow(id).nextValidStates();
    }

    /**
     * Transitions a booking to a new status. Validation of whether the transition is
     * legal is entirely delegated to {@link Booking#transitionTo(BookingStatus)}.
     */
    public BookingResponseDTO transitionStatus(Long id, String newStatus) {
        Booking booking = findBookingOrThrow(id);
        BookingStatus targetStatus = parseStatus(newStatus);
        booking.transitionTo(targetStatus);
        Booking saved = trackerRepository.save(booking);
        return bookingMapper.toResponseDTO(saved);
    }

    /** Convenience method: cancels a booking (transitions it to CANCELLED). */
    public BookingResponseDTO cancelBooking(Long id) {
        return transitionStatus(id, BookingStatus.CANCELLED.name());
    }

    /**
     * Updates the mutable, non-status details of an existing booking
     * (customer info, payment status, and type-specific fields).
     */
    public BookingResponseDTO updateBooking(Long id, BookingRequestDTO request) {
        Booking booking = findBookingOrThrow(id);

        if (request.getCustomerName() != null && !request.getCustomerName().isBlank()) {
            booking.setCustomerName(request.getCustomerName());
        }
        if (request.getCustomerContact() != null && !request.getCustomerContact().isBlank()) {
            booking.setCustomerContact(request.getCustomerContact());
        }
        if (request.getPaymentStatus() != null) {
            booking.setPaymentStatus(request.getPaymentStatus());
        }

        // Type-specific field updates - dispatched via pattern-matching instanceof, which is a
        // data-update concern, not a status-transition decision (see BookingMapper for the same rationale).
        if (booking instanceof EquipmentRental rental) {
            rental.updateDetails(
                    request.getEquipmentType() != null ? request.getEquipmentType() : rental.getEquipmentType(),
                    request.getQuantity() != null ? request.getQuantity() : rental.getQuantity(),
                    request.getSecurityDeposit() != null ? request.getSecurityDeposit() : rental.getSecurityDeposit(),
                    request.getExpectedReturnDate() != null ? request.getExpectedReturnDate() : rental.getExpectedReturnDate()
            );
        } else if (booking instanceof PlaygroundBooking playground) {
            playground.updateDetails(
                    request.getCourtType() != null ? request.getCourtType() : playground.getCourtType(),
                    request.getTimeSlot() != null ? request.getTimeSlot() : playground.getTimeSlot(),
                    request.getDurationHours() != null ? request.getDurationHours() : playground.getDurationHours(),
                    request.getLightingCharges() != null ? request.getLightingCharges() : playground.getLightingCharges()
            );
        }

        Booking saved = trackerRepository.save(booking);
        return bookingMapper.toResponseDTO(saved);
    }

    /** Permanently deletes a booking record. */
    public void deleteBooking(Long id) {
        Booking booking = findBookingOrThrow(id);
        trackerRepository.delete(booking);
    }

    // ------------------------------------------------------------------
    // Private helpers
    // ------------------------------------------------------------------

    private Booking findBookingOrThrow(Long id) {
        return trackerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
    }

    private BookingStatus parseStatus(String rawStatus) {
        try {
            return BookingStatus.valueOf(rawStatus.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BookingValidationException("Unknown booking status: " + rawStatus +
                    ". Valid values are: " + Arrays.toString(BookingStatus.values()));
        }
    }

    private void validateCreateRequest(BookingRequestDTO request) {
        if (request.getBookingType() == null) {
            throw new BookingValidationException("bookingType is required (EQUIPMENT or PLAYGROUND)");
        }
        if (request.getCustomerName() == null || request.getCustomerName().isBlank()) {
            throw new BookingValidationException("customerName is required");
        }
        if (request.getCustomerContact() == null || request.getCustomerContact().isBlank()) {
            throw new BookingValidationException("customerContact is required");
        }

        switch (request.getBookingType()) {
            case EQUIPMENT -> {
                if (request.getEquipmentType() == null || request.getEquipmentType().isBlank()) {
                    throw new BookingValidationException("equipmentType is required for equipment rentals");
                }
                if (request.getQuantity() == null || request.getQuantity() <= 0) {
                    throw new BookingValidationException("quantity must be a positive number");
                }
                if (request.getSecurityDeposit() == null || request.getSecurityDeposit() < 0) {
                    throw new BookingValidationException("securityDeposit must be zero or a positive number");
                }
                if (request.getExpectedReturnDate() == null) {
                    throw new BookingValidationException("expectedReturnDate is required for equipment rentals");
                }
            }
            case PLAYGROUND -> {
                if (request.getCourtType() == null || request.getCourtType().isBlank()) {
                    throw new BookingValidationException("courtType is required for playground bookings");
                }
                if (request.getTimeSlot() == null || request.getTimeSlot().isBlank()) {
                    throw new BookingValidationException("timeSlot is required for playground bookings");
                }
                if (request.getDurationHours() == null || request.getDurationHours() <= 0) {
                    throw new BookingValidationException("durationHours must be a positive number");
                }
                if (request.getLightingCharges() == null || request.getLightingCharges() < 0) {
                    throw new BookingValidationException("lightingCharges must be zero or a positive number");
                }
            }
        }
    }
}
