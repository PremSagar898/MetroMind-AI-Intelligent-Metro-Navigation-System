package com.metromind.service;

import com.metromind.exception.ResourceNotFoundException;
import com.metromind.model.Station;
import com.metromind.repository.StationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StationService {
    private final StationRepository stationRepository;

    public List<Station> getAllStations() {
        return stationRepository.findByIsActiveTrueOrderByName();
    }

    public Station getById(Integer id) {
        return stationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Station not found: " + id));
    }

    public List<Station> search(String query) {
        return stationRepository.searchByName(query);
    }

    public List<Station> getByLine(Integer lineId) {
        return stationRepository.findByLineIdAndIsActiveTrue(lineId);
    }

    public List<Station> getInterchanges() {
        return stationRepository.findByIsInterchangeTrue();
    }

    public Station save(Station station) {
        return stationRepository.save(station);
    }

    public Station update(Integer id, Station updated) {
        Station existing = getById(id);
        existing.setName(updated.getName());
        existing.setLatitude(updated.getLatitude());
        existing.setLongitude(updated.getLongitude());
        existing.setIsInterchange(updated.getIsInterchange());
        existing.setIsActive(updated.getIsActive());
        return stationRepository.save(existing);
    }

    public void setDelay(Integer id, Integer minutes, String message) {
        Station s = getById(id);
        s.setDelayMinutes(minutes);
        s.setDelayMessage(message);
        stationRepository.save(s);
    }
}
