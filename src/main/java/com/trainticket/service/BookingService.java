package com.trainticket.service;

import com.trainticket.dto.BookingDTOs;
import com.trainticket.exception.OverbookingException;
import com.trainticket.exception.ResourceNotFoundException;
import com.trainticket.model.*;
import com.trainticket.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TrainService trainService;
    private final StationService stationService;
    private final EmailService emailService;

    /**
     * Book tickets for a customer on a specific train.
     * Checks overbooking, calculates price (including seat surcharge), saves, and emails confirmation.
     */
    @Transactional
    public BookingDTOs.BookingResponse createBooking(BookingDTOs.BookingRequest request) {
        Train train = trainService.findById(request.getTrainId());
        Station departure = stationService.findById(request.getDepartureStationId());
        Station arrival = stationService.findById(request.getArrivalStationId());

        // ── Overbooking check ────────────────────────────────────────────────
        int currentlyBooked = bookingRepository.sumTicketsByTrain(train);
        int available = train.getCapacity() - currentlyBooked;
        if (request.getNumberOfTickets() > available) {
            throw new OverbookingException(
                    String.format("Cannot book %d tickets. Only %d seats available on train %s.",
                            request.getNumberOfTickets(), available, train.getTrainNumber()));
        }

        // ── Seat-type availability check (Problem 2) ─────────────────────────
        SeatType seatType = request.getSeatType() != null ? request.getSeatType() : SeatType.STANDARD;
        validateSeatTypeAvailability(train, seatType, request.getNumberOfTickets());

        // ── Price calculation ────────────────────────────────────────────────
        double surcharge = switch (seatType) {
            case WINDOW -> train.getWindowSeatSurcharge();
            case AISLE  -> train.getAisleSeatSurcharge();
            default     -> 0.0;
        };
        double totalPrice = (train.getBasePrice() + surcharge) * request.getNumberOfTickets();

        // ── Persist ──────────────────────────────────────────────────────────
        Booking booking = new Booking(
                request.getCustomerName(),
                request.getCustomerEmail(),
                request.getNumberOfTickets(),
                train, departure, arrival,
                seatType, totalPrice
        );
        Booking saved = bookingRepository.save(booking);

        // ── Send confirmation email ───────────────────────────────────────────
        emailService.sendBookingConfirmation(saved);

        return toResponse(saved);
    }

    public BookingDTOs.BookingResponse getBookingByReference(String reference) {
        Booking booking = bookingRepository.findByBookingReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + reference));
        return toResponse(booking);
    }

    public List<BookingDTOs.BookingResponse> getBookingsByTrain(Long trainId) {
        Train train = trainService.findById(trainId);
        return bookingRepository.findByTrain(train).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<BookingDTOs.BookingResponse> getBookingsByEmail(String email) {
        return bookingRepository.findByCustomerEmail(email).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void cancelBooking(Long id) {
        bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + id));
        bookingRepository.deleteById(id);
    }

    /**
     * For Problem 2: verify that enough preferred seats are available.
     */
    private void validateSeatTypeAvailability(Train train, SeatType seatType, int requested) {
        if (seatType == SeatType.STANDARD) return;

        int totalOfType = (seatType == SeatType.WINDOW) ? train.getWindowSeats() : train.getAisleSeats();

        // Count already booked seats of this type
        List<Booking> existingBookings = bookingRepository.findByTrain(train);
        int bookedOfType = existingBookings.stream()
                .filter(b -> b.getSeatType() == seatType)
                .mapToInt(Booking::getNumberOfTickets)
                .sum();

        int availableOfType = totalOfType - bookedOfType;
        if (requested > availableOfType) {
            throw new OverbookingException(
                    String.format("Only %d %s seats available (requested %d).",
                            availableOfType, seatType.name().toLowerCase(), requested));
        }
    }

    private BookingDTOs.BookingResponse toResponse(Booking b) {
        return new BookingDTOs.BookingResponse(
                b.getId(),
                b.getBookingReference(),
                b.getCustomerName(),
                b.getCustomerEmail(),
                b.getNumberOfTickets(),
                b.getTrain().getTrainNumber(),
                b.getTrain().getTrainName(),
                b.getDepartureStation().getName(),
                b.getArrivalStation().getName(),
                b.getTrain().getDepartureTime(),
                b.getTrain().getArrivalTime(),
                b.getSeatType(),
                b.getTotalPrice(),
                b.getBookingTime() != null ? b.getBookingTime().toString() : null
        );
    }
}
