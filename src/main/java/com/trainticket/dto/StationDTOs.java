package com.trainticket.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class StationDTOs {

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class StationRequest {
        @NotBlank(message = "Station name is required")
        private String name;

        private String city;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class StationResponse {
        private Long id;
        private String name;
        private String city;
    }
}
