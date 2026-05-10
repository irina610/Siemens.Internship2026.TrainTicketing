package com.trainticket.service;

import com.trainticket.model.Booking;
import com.trainticket.model.Train;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromAddress;

    /**
     * Send booking confirmation email to the customer.
     */
    public void sendBookingConfirmation(Booking booking) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(booking.getCustomerEmail());
            message.setSubject("Booking Confirmation - " + booking.getBookingReference());
            message.setText(buildBookingConfirmationText(booking));
            mailSender.send(message);
            log.info("Booking confirmation sent to {}", booking.getCustomerEmail());
        } catch (Exception e) {
            log.error("Failed to send booking confirmation to {}: {}", booking.getCustomerEmail(), e.getMessage());
        }
    }

    /**
     * Send delay notification to all customers on the delayed train.
     */
    public void sendDelayNotification(Train train, List<Booking> bookings, int delayMinutes, String reason) {
        for (Booking booking : bookings) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(fromAddress);
                message.setTo(booking.getCustomerEmail());
                message.setSubject("⚠ Train Delay Notification - " + train.getTrainNumber());
                message.setText(buildDelayNotificationText(booking, train, delayMinutes, reason));
                mailSender.send(message);
                log.info("Delay notification sent to {}", booking.getCustomerEmail());
            } catch (Exception e) {
                log.error("Failed to send delay notification to {}: {}", booking.getCustomerEmail(), e.getMessage());
            }
        }
    }

    private String buildBookingConfirmationText(Booking booking) {
        return String.format("""
                Dear %s,

                Your booking has been confirmed!

                ─────────────────────────────────────
                Booking Reference : %s
                Train             : %s (%s)
                From              : %s
                To                : %s
                Departure Time    : %s
                Arrival Time      : %s
                Number of Tickets : %d
                Seat Type         : %s
                Total Price       : €%.2f
                ─────────────────────────────────────

                Please keep this reference for your records.

                Thank you for choosing TrainTicket!
                """,
                booking.getCustomerName(),
                booking.getBookingReference(),
                booking.getTrain().getTrainNumber(),
                booking.getTrain().getTrainName() != null ? booking.getTrain().getTrainName() : "",
                booking.getDepartureStation().getName(),
                booking.getArrivalStation().getName(),
                booking.getTrain().getDepartureTime(),
                booking.getTrain().getArrivalTime(),
                booking.getNumberOfTickets(),
                booking.getSeatType(),
                booking.getTotalPrice()
        );
    }

    private String buildDelayNotificationText(Booking booking, Train train, int delayMinutes, String reason) {
        String reasonText = (reason != null && !reason.isBlank()) ? reason : "Operational reasons";
        return String.format("""
                Dear %s,

                We regret to inform you that your train has been delayed.

                ─────────────────────────────────────
                Booking Reference  : %s
                Train              : %s (%s)
                Delay              : %d minutes
                Reason             : %s
                ─────────────────────────────────────

                We apologize for the inconvenience.

                TrainTicket Operations Team
                """,
                booking.getCustomerName(),
                booking.getBookingReference(),
                train.getTrainNumber(),
                train.getTrainName() != null ? train.getTrainName() : "",
                delayMinutes,
                reasonText
        );
    }
}
