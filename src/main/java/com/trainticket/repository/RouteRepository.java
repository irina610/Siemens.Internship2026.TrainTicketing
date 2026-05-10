package com.trainticket.repository;

import com.trainticket.model.Route;
import com.trainticket.model.Station;
import com.trainticket.model.Train;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {

    List<Route> findByTrain(Train train);

    List<Route> findByDepartureStation(Station station);

    List<Route> findByArrivalStation(Station station);

    @Query("SELECT r FROM Route r WHERE r.train = :train ORDER BY r.stopOrder ASC")
    List<Route> findByTrainOrderByStopOrder(@Param("train") Train train);

    @Query("SELECT r FROM Route r WHERE r.departureStation = :dep AND r.arrivalStation = :arr")
    List<Route> findDirectRoutes(@Param("dep") Station departure, @Param("arr") Station arrival);

    void deleteByTrain(Train train);
}
