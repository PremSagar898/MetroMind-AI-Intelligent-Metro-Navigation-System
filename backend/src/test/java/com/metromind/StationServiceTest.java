package com.metromind;

import com.metromind.exception.ResourceNotFoundException;
import com.metromind.model.MetroLine;
import com.metromind.model.Station;
import com.metromind.repository.StationRepository;
import com.metromind.service.StationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StationServiceTest {

    @Mock StationRepository stationRepository;
    @InjectMocks StationService stationService;

    Station makeStation(int id, String name) {
        MetroLine line = MetroLine.builder().id(1).name("Red Line").colorCode("#E53935").build();
        return Station.builder().id(id).name(name).code("S"+id)
                .line(line).latitude(17.4).longitude(78.4)
                .isInterchange(false).isActive(true).delayMinutes(0).build();
    }

    @Test
    void getById_found() {
        Station s = makeStation(1, "Miyapur");
        when(stationRepository.findById(1)).thenReturn(Optional.of(s));
        assertEquals("Miyapur", stationService.getById(1).getName());
    }

    @Test
    void getById_notFound_throws() {
        when(stationRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> stationService.getById(99));
    }

    @Test
    void getAllStations_returnsList() {
        when(stationRepository.findByIsActiveTrueOrderByName())
                .thenReturn(List.of(makeStation(1, "A"), makeStation(2, "B")));
        assertEquals(2, stationService.getAllStations().size());
    }

    @Test
    void setDelay_updatesStation() {
        Station s = makeStation(1, "Ameerpet");
        when(stationRepository.findById(1)).thenReturn(Optional.of(s));
        when(stationRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        stationService.setDelay(1, 15, "Signal issue");

        assertEquals(15, s.getDelayMinutes());
        assertEquals("Signal issue", s.getDelayMessage());
        verify(stationRepository).save(s);
    }

    @Test
    void search_returnsMatchingStations() {
        when(stationRepository.searchByName("ameer"))
                .thenReturn(List.of(makeStation(11, "Ameerpet")));
        List<Station> result = stationService.search("ameer");
        assertEquals(1, result.size());
        assertEquals("Ameerpet", result.get(0).getName());
    }
}
