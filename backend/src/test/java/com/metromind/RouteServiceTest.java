package com.metromind;

import com.metromind.dto.request.RouteSearchRequest;
import com.metromind.dto.response.RouteResponse;
import com.metromind.exception.ResourceNotFoundException;
import com.metromind.model.*;
import com.metromind.repository.*;
import com.metromind.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RouteServiceTest {

    @Mock StationRepository  stationRepository;
    @Mock RouteRepository    routeRepository;
    @Mock TripRepository     tripRepository;
    @Mock MlPredictionService mlService;
    @InjectMocks RouteService routeService;

    MetroLine line;
    Station   stationA, stationB, stationC;
    Route     routeAB, routeBC;

    @BeforeEach
    void setup() {
        line = MetroLine.builder().id(1).name("Red Line").colorCode("#E53935").isActive(true).build();

        stationA = Station.builder().id(1).name("Miyapur").code("MYP")
                .line(line).latitude(17.49).longitude(78.35)
                .isInterchange(false).isActive(true).delayMinutes(0).build();
        stationB = Station.builder().id(2).name("KPHB").code("KPH")
                .line(line).latitude(17.48).longitude(78.37)
                .isInterchange(false).isActive(true).delayMinutes(0).build();
        stationC = Station.builder().id(3).name("Ameerpet").code("AMP")
                .line(line).latitude(17.43).longitude(78.44)
                .isInterchange(true).isActive(true).delayMinutes(0).build();

        routeAB = Route.builder().id(1).sourceStation(stationA).destinationStation(stationB)
                .line(line).estimatedMinutes(3).baseFare(BigDecimal.valueOf(10)).isActive(true).build();
        routeBC = Route.builder().id(2).sourceStation(stationB).destinationStation(stationC)
                .line(line).estimatedMinutes(4).baseFare(BigDecimal.valueOf(12)).isActive(true).build();

        // Build graph using real MetroGraph
        MetroGraph graph = new MetroGraph();
        graph.addEdge(stationA, stationB, routeAB);
        graph.addEdge(stationB, stationC, routeBC);
        // Inject via reflection
        try {
            var field = RouteService.class.getDeclaredField("metroGraph");
            field.setAccessible(true);
            field.set(routeService, graph);
            var mapField = RouteService.class.getDeclaredField("stationMap");
            mapField.setAccessible(true);
            mapField.set(routeService, Map.of(1, stationA, 2, stationB, 3, stationC));
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    @Test
    void findRoute_success() {
        when(stationRepository.findById(1)).thenReturn(Optional.of(stationA));
        when(stationRepository.findById(3)).thenReturn(Optional.of(stationC));
        when(mlService.getCongestionWeights()).thenReturn(Collections.emptyMap());
        when(mlService.getAverageDelayProbability(any())).thenReturn(0.1);

        RouteSearchRequest req = new RouteSearchRequest();
        req.setSourceStationId(1);
        req.setDestinationStationId(3);

        RouteResponse res = routeService.findRoute(req);
        assertNotNull(res);
        assertEquals(2, res.getTotalStops());
        assertTrue(res.getTotalMinutes() > 0);
        assertFalse(res.getSteps().isEmpty());
    }

    @Test
    void findRoute_sameStation_throws() {
        RouteSearchRequest req = new RouteSearchRequest();
        req.setSourceStationId(1);
        req.setDestinationStationId(1);
        when(stationRepository.findById(1)).thenReturn(Optional.of(stationA));
        assertThrows(IllegalArgumentException.class, () -> routeService.findRoute(req));
    }

    @Test
    void findRoute_stationNotFound_throws() {
        when(stationRepository.findById(99)).thenReturn(Optional.empty());
        RouteSearchRequest req = new RouteSearchRequest();
        req.setSourceStationId(99);
        req.setDestinationStationId(1);
        assertThrows(ResourceNotFoundException.class, () -> routeService.findRoute(req));
    }
}
