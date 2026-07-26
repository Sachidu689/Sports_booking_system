package com.sportsbooking.controller;

import com.sportsbooking.dto.BookingRequestDTO;
import com.sportsbooking.dto.BookingResponseDTO;
import com.sportsbooking.dto.StatusUpdateDTO;
import com.sportsbooking.entity.BookingStatus;
import com.sportsbooking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing every booking endpoint required by the specification.
 * All responses are wrapped in {@link ResponseEntity} with the appropriate HTTP status code.
 */
@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /** POST /api/bookings - create a new equipment rental or playground booking. */
    @PostMapping
    public ResponseEntity<BookingResponseDTO> createBooking(@Valid @RequestBody BookingRequestDTO request) {
        BookingResponseDTO created = bookingService.createBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * GET /api/bookings - list every booking, optionally filtered by status and/or type
     * via query params (e.g. /api/bookings?status=RESERVED&bookingType=EQUIPMENT).
     */
    @GetMapping
    public ResponseEntity<List<BookingResponseDTO>> getAllBookings(
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(required = false) String bookingType) {
        List<BookingResponseDTO> bookings = (status == null && bookingType == null)
                ? bookingService.getAllBookings()
                : bookingService.filterBookings(status, bookingType);
        return ResponseEntity.ok(bookings);
    }

    /** GET /api/bookings/equipment - list only equipment rental bookings. */
    @GetMapping("/equipment")
    public ResponseEntity<List<BookingResponseDTO>> getEquipmentBookings() {
        return ResponseEntity.ok(bookingService.getEquipmentBookings());
    }

    /** GET /api/bookings/playground - list only playground bookings. */
    @GetMapping("/playground")
    public ResponseEntity<List<BookingResponseDTO>> getPlaygroundBookings() {
        return ResponseEntity.ok(bookingService.getPlaygroundBookings());
    }

    /** GET /api/bookings/{id} - fetch a single booking by id. */
    @GetMapping("/{id}")
    public ResponseEntity<BookingResponseDTO> getBooking(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getBooking(id));
    }

    /**
     * GET /api/bookings/{id}/valid-transitions - the set of statuses this booking can
     * legally move to right now. The frontend uses this to render only valid action
     * buttons and must never guess based on booking type.
     */
    @GetMapping("/{id}/valid-transitions")
    public ResponseEntity<List<BookingStatus>> getValidTransitions(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getValidTransitions(id));
    }

    /** PATCH /api/bookings/{id}/status - transition a booking to a new status. */
    @PatchMapping("/{id}/status")
    public ResponseEntity<BookingResponseDTO> updateStatus(@PathVariable Long id,
                                                            @Valid @RequestBody StatusUpdateDTO statusUpdate) {
        return ResponseEntity.ok(bookingService.transitionStatus(id, statusUpdate.getStatus()));
    }

    /** PUT /api/bookings/{id} - update the mutable details of an existing booking. */
    @PutMapping("/{id}")
    public ResponseEntity<BookingResponseDTO> updateBooking(@PathVariable Long id,
                                                             @Valid @RequestBody BookingRequestDTO request) {
        return ResponseEntity.ok(bookingService.updateBooking(id, request));
    }

    /** DELETE /api/bookings/{id} - permanently remove a booking. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBooking(@PathVariable Long id) {
        bookingService.deleteBooking(id);
        return ResponseEntity.noContent().build();
    }
}
