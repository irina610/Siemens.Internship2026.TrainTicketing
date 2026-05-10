package com.trainticket.controller;

import com.trainticket.dto.BookingDTOs;
import com.trainticket.dto.TrainDTOs;
import com.trainticket.service.AdminAuthService;
import com.trainticket.service.BookingService;
import com.trainticket.service.TrainService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trains")
@RequiredArgsConstructor
public class TrainController {

    private final TrainService trainService;
    private final BookingService bookingService;
    private final AdminAuthService adminAuthService;

    // ── Public endpoints ─────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<TrainDTOs.TrainResponse>> getAllTrains() {
        return ResponseEntity.ok(trainService.getAllTrains());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TrainDTOs.TrainResponse> getTrain(@PathVariable Long id) {
        return ResponseEntity.ok(trainService.getTrainById(id));
    }

    // ── Admin: Train CRUD ─────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<TrainDTOs.TrainResponse> createTrain(
            @RequestHeader("X-Admin-Username") String username,
            @RequestHeader("X-Admin-Password") String password,
            @Valid @RequestBody TrainDTOs.TrainRequest request) {
        adminAuthService.validateAdmin(username, password);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(trainService.createTrain(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TrainDTOs.TrainResponse> updateTrain(
            @RequestHeader("X-Admin-Username") String username,
            @RequestHeader("X-Admin-Password") String password,
            @PathVariable Long id,
            @Valid @RequestBody TrainDTOs.TrainRequest request) {
        adminAuthService.validateAdmin(username, password);
        return ResponseEntity.ok(trainService.updateTrain(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTrain(
            @RequestHeader("X-Admin-Username") String username,
            @RequestHeader("X-Admin-Password") String password,
            @PathVariable Long id) {
        adminAuthService.validateAdmin(username, password);
        trainService.deleteTrain(id);
        return ResponseEntity.noContent().build();
    }

    // ── Admin: Delay ──────────────────────────────────────────────────────────

    /**
     * PATCH /api/trains/{id}/delay
     * Mark a train as delayed and notify all affected customers via email.
     */
    @PatchMapping("/{id}/delay")
    public ResponseEntity<TrainDTOs.TrainResponse> setDelay(
            @RequestHeader("X-Admin-Username") String username,
            @RequestHeader("X-Admin-Password") String password,
            @PathVariable Long id,
            @Valid @RequestBody TrainDTOs.DelayRequest request) {
        adminAuthService.validateAdmin(username, password);
        return ResponseEntity.ok(trainService.setTrainDelay(id, request));
    }

    // ── Admin: View bookings for a train ─────────────────────────────────────

    /**
     * GET /api/trains/{id}/bookings
     * Admin: view all bookings made for a specific train.
     */
    @GetMapping("/{id}/bookings")
    public ResponseEntity<List<BookingDTOs.BookingResponse>> getTrainBookings(
            @RequestHeader("X-Admin-Username") String username,
            @RequestHeader("X-Admin-Password") String password,
            @PathVariable Long id) {
        adminAuthService.validateAdmin(username, password);
        return ResponseEntity.ok(bookingService.getBookingsByTrain(id));
    }
}
