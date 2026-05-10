package com.trainticket.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.List;

public class TrainDTOs {

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class TrainRequest {
        @NotBlank(message = "Train number is required")
        private String trainNumber;

        private String trainName;

        @Min(value = 1, message = "Capacity must be at least 1")
        private int capacity;

        private LocalTime departureTime;
        private LocalTime arrivalTime;
        private double basePrice = 20.0;
        private int windowSeats = 0;
        private int aisleSeats = 0;
        private double windowSeatSurcharge = 5.0;
        private double aisleSeatSurcharge = 2.0;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class TrainResponse {
        private Long id;
        private String trainNumber;
        private String trainName;
        private int capacity;
        private int availableSeats;
        private LocalTime departureTime;
        private LocalTime arrivalTime;
        private boolean delayed;
        private int delayMinutes;
        private String delayReason;
        private double basePrice;
        private int windowSeats;
        private int aisleSeats;
        private double windowSeatSurcharge;
        private double aisleSeatSurcharge;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class DelayRequest {
        @Min(value = 0, message = "Delay minutes must be non-negative")
        private int delayMinutes;

        private String delayReason;
    }
}
