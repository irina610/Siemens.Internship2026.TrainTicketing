package com.trainticket.algorithm;

import com.trainticket.model.Route;
import com.trainticket.model.Station;
import com.trainticket.model.Train;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.*;

/**
 * BFS-based Route Finding Algorithm.
 * 
 * Models the train network as a directed graph:
 *   - Nodes  = Stations
 *   - Edges  = Train legs (a Route from station A -> station B on a given Train)
 * 
 * BFS guarantees the shortest path in terms of number of transfers.
 * Each "step" in the graph = one train leg (possibly a different train).
 */
public class RouteSearchAlgorithm {

    /**
     * Represents one leg of a journey: board trainX at stationA, alight at stationB.
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class JourneyLeg {
        private Train train;
        private Station from;
        private Station to;
        private LocalTime departureTime;
        private LocalTime arrivalTime;
    }

    /**
     * A complete journey result — one or more legs that connect origin → destination.
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class JourneyResult {
        private List<JourneyLeg> legs = new ArrayList<>();
        private boolean requiresTransfer;
        private int totalLegs;

        public JourneyResult(List<JourneyLeg> legs) {
            this.legs = legs;
            this.requiresTransfer = legs.size() > 1;
            this.totalLegs = legs.size();
        }

        public Station getOrigin() {
            return legs.isEmpty() ? null : legs.get(0).getFrom();
        }

        public Station getDestination() {
            return legs.isEmpty() ? null : legs.get(legs.size() - 1).getTo();
        }

        public LocalTime getDepartureTime() {
            return legs.isEmpty() ? null : legs.get(0).getDepartureTime();
        }

        public LocalTime getArrivalTime() {
            return legs.isEmpty() ? null : legs.get(legs.size() - 1).getArrivalTime();
        }
    }

    /**
     * BFS node: current station + the path of legs taken to reach it.
     */
    private record BfsNode(Station station, List<JourneyLeg> pathSoFar) {}

    /**
     * Build an adjacency map: stationId → list of direct Route legs departing from it.
     */
    private Map<Long, List<Route>> buildAdjacencyMap(List<Route> allRoutes) {
        Map<Long, List<Route>> adj = new HashMap<>();
        for (Route route : allRoutes) {
            adj.computeIfAbsent(route.getDepartureStation().getId(), k -> new ArrayList<>())
               .add(route);
        }
        return adj;
    }

    /**
     * Find ALL possible journeys (up to maxTransfers transfers) from origin to destination.
     * Returns an empty list when no path exists.
     *
     * @param allRoutes    every Route row in the DB
     * @param origin       departure station
     * @param destination  arrival station
     * @param maxTransfers maximum number of train changes allowed (e.g. 3)
     * @return list of JourneyResult, ordered by number of legs (fewest first)
     */
    public List<JourneyResult> findRoutes(List<Route> allRoutes,
                                          Station origin,
                                          Station destination,
                                          int maxTransfers) {

        if (origin.getId().equals(destination.getId())) {
            throw new IllegalArgumentException("Origin and destination cannot be the same station.");
        }

        Map<Long, List<Route>> adj = buildAdjacencyMap(allRoutes);
        List<JourneyResult> results = new ArrayList<>();

        // BFS queue
        Queue<BfsNode> queue = new LinkedList<>();
        queue.add(new BfsNode(origin, new ArrayList<>()));

        // Visited: stationId → minimum legs needed to reach it (allows re-visit via fewer legs)
        Map<Long, Integer> visited = new HashMap<>();
        visited.put(origin.getId(), 0);

        while (!queue.isEmpty()) {
            BfsNode current = queue.poll();
            Station currentStation = current.station();
            List<JourneyLeg> currentPath = current.pathSoFar();

            // Don't explore beyond maxTransfers+1 legs
            if (currentPath.size() > maxTransfers + 1) continue;

            List<Route> neighbors = adj.getOrDefault(currentStation.getId(), Collections.emptyList());

            for (Route route : neighbors) {
                Station nextStation = route.getArrivalStation();

                JourneyLeg leg = new JourneyLeg(
                        route.getTrain(),
                        route.getDepartureStation(),
                        route.getArrivalStation(),
                        route.getTrain().getDepartureTime(),
                        route.getTrain().getArrivalTime()
                );

                List<JourneyLeg> newPath = new ArrayList<>(currentPath);
                newPath.add(leg);

                if (nextStation.getId().equals(destination.getId())) {
                    // Found a complete journey
                    results.add(new JourneyResult(newPath));
                } else {
                    // Only enqueue if we haven't visited with fewer or equal legs
                    int legsToNext = newPath.size();
                    if (!visited.containsKey(nextStation.getId()) ||
                        visited.get(nextStation.getId()) > legsToNext) {

                        visited.put(nextStation.getId(), legsToNext);
                        if (legsToNext <= maxTransfers + 1) {
                            queue.add(new BfsNode(nextStation, newPath));
                        }
                    }
                }
            }
        }

        // Sort by number of legs (direct first, then 1 transfer, etc.)
        results.sort(Comparator.comparingInt(r -> r.getLegs().size()));
        return results;
    }
}
