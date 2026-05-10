package com.trainticket.controller;

import com.trainticket.dto.RouteDTOs;
import com.trainticket.service.AdminAuthService;
import com.trainticket.service.RouteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/routes")
@RequiredArgsConstructor
public class AdminRouteController {

    private final RouteService routeService;
    private final AdminAuthService adminAuthService;

    /**
     * POST /api/admin/routes
     * Create or replace the full route for a train.
     * Body: { "trainId": 1, "stationIds": [1, 2, 3] }
     */
    @PostMapping
    public ResponseEntity<List<RouteDTOs.RouteResponse>> createRoute(
            @RequestHeader("X-Admin-Username") String username,
            @RequestHeader("X-Admin-Password") String password,
            @Valid @RequestBody RouteDTOs.RouteRequest request) {
        adminAuthService.validateAdmin(username, password);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(routeService.createRoute(request));
    }

    /**
     * GET /api/admin/routes
     */
    @GetMapping
    public ResponseEntity<List<RouteDTOs.RouteResponse>> getAllRoutes(
            @RequestHeader("X-Admin-Username") String username,
            @RequestHeader("X-Admin-Password") String password) {
        adminAuthService.validateAdmin(username, password);
        return ResponseEntity.ok(routeService.getAllRoutes());
    }

    /**
     * DELETE /api/admin/routes/{routeId}
     * Delete a single route leg by ID.
     */
    @DeleteMapping("/{routeId}")
    public ResponseEntity<Void> deleteRoute(
            @RequestHeader("X-Admin-Username") String username,
            @RequestHeader("X-Admin-Password") String password,
            @PathVariable Long routeId) {
        adminAuthService.validateAdmin(username, password);
        routeService.deleteRoute(routeId);
        return ResponseEntity.noContent().build();
    }

    /**
     * DELETE /api/admin/routes/trains/{trainId}
     * Delete all route legs for a train.
     */
    @DeleteMapping("/trains/{trainId}")
    public ResponseEntity<Void> deleteRoutesByTrain(
            @RequestHeader("X-Admin-Username") String username,
            @RequestHeader("X-Admin-Password") String password,
            @PathVariable Long trainId) {
        adminAuthService.validateAdmin(username, password);
        routeService.deleteRoutesByTrain(trainId);
        return ResponseEntity.noContent().build();
    }
}
