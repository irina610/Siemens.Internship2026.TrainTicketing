package com.trainticket.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.List;

public class RouteDTOs {

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class RouteRequest {
        @NotNull(message = "Train ID is required")
        private Long trainId;

        // Ordered list of station IDs forming the complete route
        @NotNull(message = "Station IDs are required")
        private List<Long> stationIds;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class RouteResponse {
        private Long id;
        private String trainNumber;
        private String departureStation;
        private String arrivalStation;
        private int stopOrder;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class JourneySearchRequest {
        @NotNull(message = "Departure station ID is required")
        private Long departureStationId;

        @NotNull(message = "Arrival station ID is required")
        private Long arrivalStationId;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class JourneyLegDTO {
        private String trainNumber;
        private String trainName;
        private String fromStation;
        private String toStation;
        private LocalTime departureTime;
        private LocalTime arrivalTime;
        private boolean delayed;
        private int delayMinutes;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class JourneyResultDTO {
        private List<JourneyLegDTO> legs;
        private boolean requiresTransfer;
        private int totalLegs;
        private String originStation;
        private String destinationStation;
        private LocalTime overallDeparture;
        private LocalTime overallArrival;
    }
}
