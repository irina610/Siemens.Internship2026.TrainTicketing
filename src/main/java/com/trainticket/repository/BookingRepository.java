package com.trainticket.repository;

import com.trainticket.model.Booking;
import com.trainticket.model.Train;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByTrain(Train train);

    Optional<Booking> findByBookingReference(String bookingReference);

    List<Booking> findByCustomerEmail(String email);

    @Query("SELECT COALESCE(SUM(b.numberOfTickets), 0) FROM Booking b WHERE b.train = :train")
    int sumTicketsByTrain(@Param("train") Train train);
}
