package com.trainticket.config;

import com.trainticket.model.Route;
import com.trainticket.model.Station;
import com.trainticket.model.Train;
import com.trainticket.repository.RouteRepository;
import com.trainticket.repository.StationRepository;
import com.trainticket.repository.TrainRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.List;

/**
 * Loads realistic Romanian train data on startup so you can test every
 * endpoint immediately without any manual setup.
 *
 * Network:
 *   Cluj-Napoca ──► Brasov ──► Bucuresti Nord
 *                      └──► Sinaia
 *   Timisoara Nord ──► Cluj-Napoca
 *
 * Trains:
 *   IC 501  Cluj → Brasov → Bucuresti   08:00–14:30  cap 120
 *   IC 502  Timisoara → Cluj            07:00–10:00  cap 100
 *   R  201  Brasov → Sinaia             09:00–09:45  cap  60
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final StationRepository stationRepository;
    private final TrainRepository trainRepository;
    private final RouteRepository routeRepository;

    @Override
    public void run(String... args) {
        if (stationRepository.count() > 0) return; // already initialised

        // ── Stations ──────────────────────────────────────────────────────────
        Station cluj      = save(new Station("Cluj-Napoca",    "Cluj-Napoca"));
        Station brasov    = save(new Station("Brasov",         "Brasov"));
        Station bucuresti = save(new Station("Bucuresti Nord", "Bucuresti"));
        Station sinaia    = save(new Station("Sinaia",         "Sinaia"));
        Station timisoara = save(new Station("Timisoara Nord", "Timisoara"));

        // ── Trains ────────────────────────────────────────────────────────────
        Train ic501 = saveTrain("IC 501", "InterCity Ardeal",  120,
                                LocalTime.of(8, 0), LocalTime.of(14, 30), 45.0, 20, 20, 8.0, 4.0);

        Train ic502 = saveTrain("IC 502", "InterCity Banat",   100,
                                LocalTime.of(7, 0), LocalTime.of(10, 0),  35.0, 15, 15, 6.0, 3.0);

        Train r201  = saveTrain("R 201",  "Regional Prahova",   60,
                                LocalTime.of(9, 0), LocalTime.of(9, 45),  18.0, 10, 10, 3.0, 1.5);

        // ── Routes ────────────────────────────────────────────────────────────
        // IC 501: Cluj → Brasov → Bucuresti
        saveRoute(ic501, cluj,      brasov,    0);
        saveRoute(ic501, brasov,    bucuresti, 1);

        // IC 502: Timisoara → Cluj
        saveRoute(ic502, timisoara, cluj,      0);

        // R 201: Brasov → Sinaia
        saveRoute(r201,  brasov,    sinaia,    0);

        log.info("✔ Sample data loaded — 5 stations, 3 trains, 4 route legs.");
        log.info("  Try: GET /api/journeys/search?departureStationId=5&arrivalStationId=3");
        log.info("  (Timisoara → Bucuresti via Cluj + Brasov — 2 transfers)");
    }

    private Station save(Station s) {
        return stationRepository.save(s);
    }

    private Train saveTrain(String number, String name, int cap,
                            LocalTime dep, LocalTime arr, double price,
                            int win, int aisle, double winSurch, double aisleSurch) {
        Train t = new Train();
        t.setTrainNumber(number);
        t.setTrainName(name);
        t.setCapacity(cap);
        t.setDepartureTime(dep);
        t.setArrivalTime(arr);
        t.setBasePrice(price);
        t.setWindowSeats(win);
        t.setAisleSeats(aisle);
        t.setWindowSeatSurcharge(winSurch);
        t.setAisleSeatSurcharge(aisleSurch);
        return trainRepository.save(t);
    }

    private void saveRoute(Train train, Station from, Station to, int order) {
        routeRepository.save(new Route(from, to, order, train));
    }
}
