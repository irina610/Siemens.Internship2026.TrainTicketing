package com.trainticket.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Customer name cannot be blank")
    @Column(nullable = false)
    private String customerName;

    @Email(message = "Invalid email address")
    @NotBlank(message = "Customer email cannot be blank")
    @Column(nullable = false)
    private String customerEmail;

    @Min(value = 1, message = "Number of tickets must be at least 1")
    @Column(nullable = false)
    private int numberOfTickets;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "train_id", nullable = false)
    private Train train;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "departure_station_id", nullable = false)
    private Station departureStation;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "arrival_station_id", nullable = false)
    private Station arrivalStation;

    @Column(nullable = false)
    private LocalDateTime bookingTime;

    @Column(nullable = false)
    private String bookingReference;

    // Problem 2: Seat preference
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatType seatType = SeatType.STANDARD;

    @Column(nullable = false)
    private double totalPrice = 0.0;

    @PrePersist
    protected void onCreate() {
        bookingTime = LocalDateTime.now();
        if (bookingReference == null) {
            bookingReference = "BK-" + System.currentTimeMillis();
        }
    }

    public Booking(String customerName, String customerEmail, int numberOfTickets,
                   Train train, Station departureStation, Station arrivalStation,
                   SeatType seatType, double totalPrice) {
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.numberOfTickets = numberOfTickets;
        this.train = train;
        this.departureStation = departureStation;
        this.arrivalStation = arrivalStation;
        this.seatType = seatType;
        this.totalPrice = totalPrice;
        this.bookingReference = "BK-" + System.currentTimeMillis();
    }
}
