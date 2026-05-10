package com.trainticket.controller;

import com.trainticket.dto.RouteDTOs;
import com.trainticket.service.RouteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/journeys")
@RequiredArgsConstructor
public class RouteController {

    private final RouteService routeService;

    /**
     * GET /api/journeys/search?departureStationId=1&arrivalStationId=3
     * Find all possible journeys (direct and with transfers) between two stations.
     */
    @GetMapping("/search")
    public ResponseEntity<List<RouteDTOs.JourneyResultDTO>> searchJourneys(
            @RequestParam Long departureStationId,
            @RequestParam Long arrivalStationId) {
        return ResponseEntity.ok(routeService.findJourneys(departureStationId, arrivalStationId));
    }

    /**
     * GET /api/journeys/trains/{trainId}/routes
     * Get all route legs for a specific train.
     */
    @GetMapping("/trains/{trainId}/routes")
    public ResponseEntity<List<RouteDTOs.RouteResponse>> getTrainRoutes(
            @PathVariable Long trainId) {
        return ResponseEntity.ok(routeService.getRoutesByTrain(trainId));
    }
}
