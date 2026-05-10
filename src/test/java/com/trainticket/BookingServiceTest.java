package com.trainticket;

import com.trainticket.dto.BookingDTOs;
import com.trainticket.exception.OverbookingException;
import com.trainticket.model.*;
import com.trainticket.repository.BookingRepository;
import com.trainticket.service.BookingService;
import com.trainticket.service.EmailService;
import com.trainticket.service.StationService;
import com.trainticket.service.TrainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BookingServiceTest {

    @Mock private BookingRepository bookingRepository;
    @Mock private TrainService trainService;
    @Mock private StationService stationService;
    @Mock private EmailService emailService;

    @InjectMocks private BookingService bookingService;

    private Train train;
    private Station cluj;
    private Station brasov;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        train = new Train();
        train.setId(1L);
        train.setTrainNumber("IC 501");
        train.setCapacity(100);
        train.setBasePrice(45.0);
        train.setWindowSeats(20);
        train.setAisleSeats(20);
        train.setWindowSeatSurcharge(8.0);
        train.setAisleSeatSurcharge(4.0);
        train.setDepartureTime(LocalTime.of(8, 0));
        train.setArrivalTime(LocalTime.of(14, 30));

        cluj = new Station(1L, "Cluj-Napoca", "Cluj-Napoca");
        brasov = new Station(2L, "Brasov", "Brasov");
    }

    @Test
    void createBooking_Success() {
        BookingDTOs.BookingRequest req = new BookingDTOs.BookingRequest(
                "Ion Popescu", "ion@test.com", 2, 1L, 1L, 2L, SeatType.STANDARD);

        when(trainService.findById(1L)).thenReturn(train);
        when(stationService.findById(1L)).thenReturn(cluj);
        when(stationService.findById(2L)).thenReturn(brasov);
        when(bookingRepository.sumTicketsByTrain(train)).thenReturn(50);
        when(bookingRepository.findByTrain(train)).thenReturn(Collections.emptyList());

        Booking savedBooking = new Booking("Ion Popescu", "ion@test.com", 2,
                train, cluj, brasov, SeatType.STANDARD, 90.0);
        savedBooking.setId(1L);
        savedBooking.setBookingReference("BK-123");

        when(bookingRepository.save(any(Booking.class))).thenReturn(savedBooking);
        doNothing().when(emailService).sendBookingConfirmation(any());

        BookingDTOs.BookingResponse response = bookingService.createBooking(req);

        assertNotNull(response);
        assertEquals("Ion Popescu", response.getCustomerName());
        verify(emailService, times(1)).sendBookingConfirmation(any());
    }

    @Test
    void createBooking_OverbookingThrowsException() {
        BookingDTOs.BookingRequest req = new BookingDTOs.BookingRequest(
                "Ion Popescu", "ion@test.com", 10, 1L, 1L, 2L, SeatType.STANDARD);

        when(trainService.findById(1L)).thenReturn(train);
        when(stationService.findById(1L)).thenReturn(cluj);
        when(stationService.findById(2L)).thenReturn(brasov);
        // 95 already booked — only 5 left
        when(bookingRepository.sumTicketsByTrain(train)).thenReturn(95);

        assertThrows(OverbookingException.class, () -> bookingService.createBooking(req));
        verify(emailService, never()).sendBookingConfirmation(any());
    }

    @Test
    void createBooking_WindowSeatSurcharge() {
        BookingDTOs.BookingRequest req = new BookingDTOs.BookingRequest(
                "Maria Ionescu", "maria@test.com", 1, 1L, 1L, 2L, SeatType.WINDOW);

        when(trainService.findById(1L)).thenReturn(train);
        when(stationService.findById(1L)).thenReturn(cluj);
        when(stationService.findById(2L)).thenReturn(brasov);
        when(bookingRepository.sumTicketsByTrain(train)).thenReturn(0);
        when(bookingRepository.findByTrain(train)).thenReturn(Collections.emptyList());

        Booking savedBooking = new Booking("Maria Ionescu", "maria@test.com", 1,
                train, cluj, brasov, SeatType.WINDOW, 53.0); // 45 + 8
        savedBooking.setId(2L);
        savedBooking.setBookingReference("BK-456");

        when(bookingRepository.save(any())).thenReturn(savedBooking);
        doNothing().when(emailService).sendBookingConfirmation(any());

        BookingDTOs.BookingResponse response = bookingService.createBooking(req);

        assertEquals(53.0, response.getTotalPrice(), 0.01);
        assertEquals(SeatType.WINDOW, response.getSeatType());
    }
}
