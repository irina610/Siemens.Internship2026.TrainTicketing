package com.trainticket.service;

import com.trainticket.dto.StationDTOs;
import com.trainticket.exception.ResourceNotFoundException;
import com.trainticket.model.Station;
import com.trainticket.repository.StationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StationService {

    private final StationRepository stationRepository;

    public List<StationDTOs.StationResponse> getAllStations() {
        return stationRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public StationDTOs.StationResponse getStationById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional
    public StationDTOs.StationResponse createStation(StationDTOs.StationRequest request) {
        if (stationRepository.existsByNameIgnoreCase(request.getName())) {
            throw new IllegalArgumentException("Station with name '" + request.getName() + "' already exists.");
        }
        Station station = new Station(request.getName(), request.getCity());
        return toResponse(stationRepository.save(station));
    }

    @Transactional
    public StationDTOs.StationResponse updateStation(Long id, StationDTOs.StationRequest request) {
        Station station = findById(id);
        station.setName(request.getName());
        station.setCity(request.getCity());
        return toResponse(stationRepository.save(station));
    }

    @Transactional
    public void deleteStation(Long id) {
        findById(id);
        stationRepository.deleteById(id);
    }

    public Station findById(Long id) {
        return stationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Station not found with ID: " + id));
    }

    public Station findByName(String name) {
        return stationRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new ResourceNotFoundException("Station not found: " + name));
    }

    private StationDTOs.StationResponse toResponse(Station s) {
        return new StationDTOs.StationResponse(s.getId(), s.getName(), s.getCity());
    }
}
