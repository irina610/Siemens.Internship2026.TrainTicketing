package com.trainticket.repository;

import com.trainticket.model.Train;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrainRepository extends JpaRepository<Train, Long> {
    Optional<Train> findByTrainNumberIgnoreCase(String trainNumber);
    boolean existsByTrainNumberIgnoreCase(String trainNumber);
    List<Train> findByDelayed(boolean delayed);
}
