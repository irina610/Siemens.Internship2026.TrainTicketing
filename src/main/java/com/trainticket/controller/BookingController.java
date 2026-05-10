package com.trainticket.controller;

import com.trainticket.dto.BookingDTOs;
import com.trainticket.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    /**
     * POST /api/bookings
     * Book tickets on a train. Prevents overbooking and sends confirmation email.
     */
    @PostMapping
    public ResponseEntity<BookingDTOs.BookingResponse> createBooking(
            @Valid @RequestBody BookingDTOs.BookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookingService.createBooking(request));
    }

    /**
     * GET /api/bookings/reference/{ref}
     * Retrieve a booking by reference number.
     */
    @GetMapping("/reference/{reference}")
    public ResponseEntity<BookingDTOs.BookingResponse> getByReference(
            @PathVariable String reference) {
        return ResponseEntity.ok(bookingService.getBookingByReference(reference));
    }

    /**
     * GET /api/bookings/customer?email=...
     * Retrieve all bookings for a customer email.
     */
    @GetMapping("/customer")
    public ResponseEntity<List<BookingDTOs.BookingResponse>> getByCustomer(
            @RequestParam String email) {
        return ResponseEntity.ok(bookingService.getBookingsByEmail(email));
    }
}
