package com.trainticket.dto;

import com.trainticket.model.SeatType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.List;

// ─── Booking DTOs ───────────────────────────────────────────────────────────

public class BookingDTOs {

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class BookingRequest {
        @NotBlank(message = "Customer name is required")
        private String customerName;

        @Email(message = "Valid email required")
        @NotBlank(message = "Customer email is required")
        private String customerEmail;

        @Min(value = 1, message = "At least 1 ticket required")
        private int numberOfTickets;

        @NotNull(message = "Train ID is required")
        private Long trainId;

        @NotNull(message = "Departure station ID is required")
        private Long departureStationId;

        @NotNull(message = "Arrival station ID is required")
        private Long arrivalStationId;

        private SeatType seatType = SeatType.STANDARD;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class BookingResponse {
        private Long id;
        private String bookingReference;
        private String customerName;
        private String customerEmail;
        private int numberOfTickets;
        private String trainNumber;
        private String trainName;
        private String departureStation;
        private String arrivalStation;
        private LocalTime departureTime;
        private LocalTime arrivalTime;
        private SeatType seatType;
        private double totalPrice;
        private String bookingTime;
    }
}
