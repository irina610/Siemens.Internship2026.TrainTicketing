package com.trainticket.controller;

import com.trainticket.dto.StationDTOs;
import com.trainticket.service.AdminAuthService;
import com.trainticket.service.StationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stations")
@RequiredArgsConstructor
public class StationController {

    private final StationService stationService;
    private final AdminAuthService adminAuthService;

    @GetMapping
    public ResponseEntity<List<StationDTOs.StationResponse>> getAllStations() {
        return ResponseEntity.ok(stationService.getAllStations());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StationDTOs.StationResponse> getStation(@PathVariable Long id) {
        return ResponseEntity.ok(stationService.getStationById(id));
    }

    // ── Admin endpoints ──────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<StationDTOs.StationResponse> createStation(
            @RequestHeader("X-Admin-Username") String username,
            @RequestHeader("X-Admin-Password") String password,
            @Valid @RequestBody StationDTOs.StationRequest request) {
        adminAuthService.validateAdmin(username, password);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(stationService.createStation(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StationDTOs.StationResponse> updateStation(
            @RequestHeader("X-Admin-Username") String username,
            @RequestHeader("X-Admin-Password") String password,
            @PathVariable Long id,
            @Valid @RequestBody StationDTOs.StationRequest request) {
        adminAuthService.validateAdmin(username, password);
        return ResponseEntity.ok(stationService.updateStation(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStation(
            @RequestHeader("X-Admin-Username") String username,
            @RequestHeader("X-Admin-Password") String password,
            @PathVariable Long id) {
        adminAuthService.validateAdmin(username, password);
        stationService.deleteStation(id);
        return ResponseEntity.noContent().build();
    }
}
