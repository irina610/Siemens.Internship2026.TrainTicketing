package com.trainticket.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trains")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Train {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Train number cannot be blank")
    @Column(nullable = false, unique = true)
    private String trainNumber;

    @Column
    private String trainName;

    @Min(value = 1, message = "Capacity must be at least 1")
    @Column(nullable = false)
    private int capacity;

    @Column
    private LocalTime departureTime;

    @Column
    private LocalTime arrivalTime;

    @Column(nullable = false)
    private boolean delayed = false;

    @Column
    private int delayMinutes = 0;

    @Column
    private String delayReason;

    @OneToMany(mappedBy = "train", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Route> routes = new ArrayList<>();

    @OneToMany(mappedBy = "train", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Booking> bookings = new ArrayList<>();

    // Seat type support (Problem 2)
    @Column(nullable = false)
    private int windowSeats = 0;

    @Column(nullable = false)
    private int aisleSeats = 0;

    @Column(nullable = false)
    private double windowSeatSurcharge = 5.0;

    @Column(nullable = false)
    private double aisleSeatSurcharge = 2.0;

    @Column(nullable = false)
    private double basePrice = 20.0;

    public Train(String trainNumber, String trainName, int capacity, LocalTime departureTime, LocalTime arrivalTime) {
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.capacity = capacity;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.windowSeats = capacity / 3;
        this.aisleSeats = capacity / 3;
    }
}
