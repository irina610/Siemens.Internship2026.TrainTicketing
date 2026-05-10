package com.trainticket.service;

import com.trainticket.algorithm.RouteSearchAlgorithm;
import com.trainticket.dto.RouteDTOs;
import com.trainticket.exception.NoRouteFoundException;
import com.trainticket.exception.ResourceNotFoundException;
import com.trainticket.model.Route;
import com.trainticket.model.Station;
import com.trainticket.model.Train;
import com.trainticket.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RouteService {

    private final RouteRepository routeRepository;
    private final TrainService trainService;
    private final StationService stationService;
    private final RouteSearchAlgorithm routeSearchAlgorithm;

    public List<RouteDTOs.RouteResponse> getAllRoutes() {
        return routeRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<RouteDTOs.RouteResponse> getRoutesByTrain(Long trainId) {
        Train train = trainService.findById(trainId);
        return routeRepository.findByTrainOrderByStopOrder(train).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Creates a full route for a train from an ordered list of station IDs.
     * E.g. stationIds = [Cluj, Brasov, Bucuresti] creates two legs:
     *   Cluj → Brasov (stopOrder=0)
     *   Brasov → Bucuresti (stopOrder=1)
     */
    @Transactional
    public List<RouteDTOs.RouteResponse> createRoute(RouteDTOs.RouteRequest request) {
        Train train = trainService.findById(request.getTrainId());
        List<Long> stationIds = request.getStationIds();

        if (stationIds == null || stationIds.size() < 2) {
            throw new IllegalArgumentException("A route requires at least 2 stations.");
        }

        // Remove existing routes for this train
        routeRepository.deleteByTrain(train);

        List<Route> saved = new ArrayList<>();
        for (int i = 0; i < stationIds.size() - 1; i++) {
            Station departure = stationService.findById(stationIds.get(i));
            Station arrival = stationService.findById(stationIds.get(i + 1));
            Route route = new Route(departure, arrival, i, train);
            saved.add(routeRepository.save(route));
        }

        return saved.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public void deleteRoute(Long routeId) {
        routeRepository.findById(routeId)
                .orElseThrow(() -> new ResourceNotFoundException("Route not found with ID: " + routeId));
        routeRepository.deleteById(routeId);
    }

    @Transactional
    public void deleteRoutesByTrain(Long trainId) {
        Train train = trainService.findById(trainId);
        routeRepository.deleteByTrain(train);
    }

    /**
     * Find all possible journeys between two stations using BFS.
     */
    public List<RouteDTOs.JourneyResultDTO> findJourneys(Long departureStationId, Long arrivalStationId) {
        Station origin = stationService.findById(departureStationId);
        Station destination = stationService.findById(arrivalStationId);

        List<Route> allRoutes = routeRepository.findAll();

        if (allRoutes.isEmpty()) {
            throw new NoRouteFoundException(
                    "No routes are configured in the system.");
        }

        List<RouteSearchAlgorithm.JourneyResult> journeys =
                routeSearchAlgorithm.findRoutes(allRoutes, origin, destination, 3);

        if (journeys.isEmpty()) {
            throw new NoRouteFoundException(
                    "No route found between '" + origin.getName() + "' and '" + destination.getName() +
                    "'. Stations may not be connected, even with transfers.");
        }

        return journeys.stream().map(this::toJourneyDTO).collect(Collectors.toList());
    }

    private RouteDTOs.JourneyResultDTO toJourneyDTO(RouteSearchAlgorithm.JourneyResult jr) {
        List<RouteDTOs.JourneyLegDTO> legDTOs = jr.getLegs().stream().map(leg -> {
            Train t = leg.getTrain();
            return new RouteDTOs.JourneyLegDTO(
                    t.getTrainNumber(), t.getTrainName(),
                    leg.getFrom().getName(), leg.getTo().getName(),
                    leg.getDepartureTime(), leg.getArrivalTime(),
                    t.isDelayed(), t.getDelayMinutes()
            );
        }).collect(Collectors.toList());

        return new RouteDTOs.JourneyResultDTO(
                legDTOs,
                jr.isRequiresTransfer(),
                jr.getTotalLegs(),
                jr.getOrigin() != null ? jr.getOrigin().getName() : "",
                jr.getDestination() != null ? jr.getDestination().getName() : "",
                jr.getDepartureTime(),
                jr.getArrivalTime()
        );
    }

    private RouteDTOs.RouteResponse toResponse(Route r) {
        return new RouteDTOs.RouteResponse(
                r.getId(),
                r.getTrain().getTrainNumber(),
                r.getDepartureStation().getName(),
                r.getArrivalStation().getName(),
                r.getStopOrder()
        );
    }
}
