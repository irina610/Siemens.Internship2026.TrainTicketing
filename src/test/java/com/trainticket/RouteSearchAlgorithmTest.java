package com.trainticket;

import com.trainticket.algorithm.RouteSearchAlgorithm;
import com.trainticket.exception.NoRouteFoundException;
import com.trainticket.model.Route;
import com.trainticket.model.Station;
import com.trainticket.model.Train;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RouteSearchAlgorithmTest {

    private RouteSearchAlgorithm algorithm;

    private Station cluj, brasov, bucuresti, sinaia, timisoara;
    private Train ic501, ic502, r201;

    @BeforeEach
    void setUp() {
        algorithm = new RouteSearchAlgorithm();

        cluj      = new Station(1L, "Cluj-Napoca",    "Cluj");
        brasov    = new Station(2L, "Brasov",         "Brasov");
        bucuresti = new Station(3L, "Bucuresti Nord", "Bucuresti");
        sinaia    = new Station(4L, "Sinaia",         "Sinaia");
        timisoara = new Station(5L, "Timisoara Nord", "Timisoara");

        ic501 = new Train("IC 501", "InterCity Ardeal", 120,
                LocalTime.of(8, 0), LocalTime.of(14, 30));
        ic502 = new Train("IC 502", "InterCity Banat",  100,
                LocalTime.of(7, 0), LocalTime.of(10, 0));
        r201  = new Train("R 201",  "Regional Prahova",  60,
                LocalTime.of(9, 0), LocalTime.of(9, 45));
    }

    private List<Route> buildRoutes() {
        return Arrays.asList(
                new Route(cluj,      brasov,    0, ic501),
                new Route(brasov,    bucuresti, 1, ic501),
                new Route(timisoara, cluj,      0, ic502),
                new Route(brasov,    sinaia,    0, r201)
        );
    }

    @Test
    void directRoute_ClujToBrasov() {
        List<RouteSearchAlgorithm.JourneyResult> results =
                algorithm.findRoutes(buildRoutes(), cluj, brasov, 3);

        assertFalse(results.isEmpty());
        assertEquals(1, results.get(0).getLegs().size());
        assertFalse(results.get(0).isRequiresTransfer());
    }

    @Test
    void directRoute_ClujToBucuresti() {
        List<RouteSearchAlgorithm.JourneyResult> results =
                algorithm.findRoutes(buildRoutes(), cluj, bucuresti, 3);

        assertFalse(results.isEmpty());
        // Should find Cluj→Brasov→Bucuresti (2 legs, 1 transfer)
        RouteSearchAlgorithm.JourneyResult best = results.get(0);
        assertEquals(2, best.getLegs().size());
        assertTrue(best.isRequiresTransfer());
    }

    @Test
    void routeWithTwoTransfers_TimisoaraToBucuresti() {
        List<RouteSearchAlgorithm.JourneyResult> results =
                algorithm.findRoutes(buildRoutes(), timisoara, bucuresti, 3);

        assertFalse(results.isEmpty());
        // Timisoara→Cluj (IC502), Cluj→Brasov (IC501), Brasov→Bucuresti (IC501)
        RouteSearchAlgorithm.JourneyResult best = results.get(0);
        assertEquals(3, best.getLegs().size());
    }

    @Test
    void noRoute_BrasovToTimisoara_ThrowsNothing_ReturnsEmpty() {
        // No route from Brasov back to Timisoara
        List<RouteSearchAlgorithm.JourneyResult> results =
                algorithm.findRoutes(buildRoutes(), brasov, timisoara, 3);
        assertTrue(results.isEmpty());
    }

    @Test
    void sameOriginAndDestination_ThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> algorithm.findRoutes(buildRoutes(), cluj, cluj, 3));
    }
}
