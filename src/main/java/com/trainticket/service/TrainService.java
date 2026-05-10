package com.trainticket.service;

import com.trainticket.dto.TrainDTOs;
import com.trainticket.exception.ResourceNotFoundException;
import com.trainticket.model.Booking;
import com.trainticket.model.Train;
import com.trainticket.repository.BookingRepository;
import com.trainticket.repository.TrainRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrainService {

    private final TrainRepository trainRepository;
    private final BookingRepository bookingRepository;
    private final EmailService emailService;

    public List<TrainDTOs.TrainResponse> getAllTrains() {
        return trainRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public TrainDTOs.TrainResponse getTrainById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional
    public TrainDTOs.TrainResponse createTrain(TrainDTOs.TrainRequest request) {
        if (trainRepository.existsByTrainNumberIgnoreCase(request.getTrainNumber())) {
            throw new IllegalArgumentException("Train with number '" + request.getTrainNumber() + "' already exists.");
        }
        Train train = new Train();
        train.setTrainNumber(request.getTrainNumber());
        train.setTrainName(request.getTrainName());
        train.setCapacity(request.getCapacity());
        train.setDepartureTime(request.getDepartureTime());
        train.setArrivalTime(request.getArrivalTime());
        train.setBasePrice(request.getBasePrice());
        train.setWindowSeats(request.getWindowSeats());
        train.setAisleSeats(request.getAisleSeats());
        train.setWindowSeatSurcharge(request.getWindowSeatSurcharge());
        train.setAisleSeatSurcharge(request.getAisleSeatSurcharge());
        return toResponse(trainRepository.save(train));
    }

    @Transactional
    public TrainDTOs.TrainResponse updateTrain(Long id, TrainDTOs.TrainRequest request) {
        Train train = findById(id);
        train.setTrainNumber(request.getTrainNumber());
        train.setTrainName(request.getTrainName());
        train.setCapacity(request.getCapacity());
        train.setDepartureTime(request.getDepartureTime());
        train.setArrivalTime(request.getArrivalTime());
        train.setBasePrice(request.getBasePrice());
        train.setWindowSeats(request.getWindowSeats());
        train.setAisleSeats(request.getAisleSeats());
        train.setWindowSeatSurcharge(request.getWindowSeatSurcharge());
        train.setAisleSeatSurcharge(request.getAisleSeatSurcharge());
        return toResponse(trainRepository.save(train));
    }

    @Transactional
    public void deleteTrain(Long id) {
        findById(id);
        trainRepository.deleteById(id);
    }

    /**
     * Mark a train as delayed and email all affected customers.
     */
    @Transactional
    public TrainDTOs.TrainResponse setTrainDelay(Long id, TrainDTOs.DelayRequest request) {
        Train train = findById(id);
        train.setDelayed(request.getDelayMinutes() > 0);
        train.setDelayMinutes(request.getDelayMinutes());
        train.setDelayReason(request.getDelayReason());
        Train saved = trainRepository.save(train);

        if (request.getDelayMinutes() > 0) {
            List<Booking> affectedBookings = bookingRepository.findByTrain(saved);
            if (!affectedBookings.isEmpty()) {
                emailService.sendDelayNotification(saved, affectedBookings,
                        request.getDelayMinutes(), request.getDelayReason());
            }
        }
        return toResponse(saved);
    }

    public int getAvailableSeats(Train train) {
        int booked = bookingRepository.sumTicketsByTrain(train);
        return train.getCapacity() - booked;
    }

    public Train findById(Long id) {
        return trainRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Train not found with ID: " + id));
    }

    private TrainDTOs.TrainResponse toResponse(Train t) {
        int available = getAvailableSeats(t);
        return new TrainDTOs.TrainResponse(
                t.getId(), t.getTrainNumber(), t.getTrainName(),
                t.getCapacity(), available,
                t.getDepartureTime(), t.getArrivalTime(),
                t.isDelayed(), t.getDelayMinutes(), t.getDelayReason(),
                t.getBasePrice(), t.getWindowSeats(), t.getAisleSeats(),
                t.getWindowSeatSurcharge(), t.getAisleSeatSurcharge()
        );
    }
}
