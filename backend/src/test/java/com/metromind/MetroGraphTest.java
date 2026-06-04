package com.metromind;

import com.metromind.model.*;
import com.metromind.service.MetroGraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class MetroGraphTest {

    MetroGraph graph;
    MetroLine line;

    @BeforeEach
    void setup() {
        graph = new MetroGraph();
        line  = MetroLine.builder().id(1).name("Red Line").colorCode("#E53935").build();
    }

    Station st(int id, String name, boolean interchange) {
        Station s = new Station();
        s.setId(id); s.setName(name); s.setCode("S" + id);
        s.setLine(line); s.setLatitude(0.0); s.setLongitude(0.0);
        s.setIsInterchange(interchange); s.setIsActive(true); s.setDelayMinutes(0);
        return s;
    }

    Route route(Station src, Station dst, int mins, double fare) {
        return Route.builder()
                .sourceStation(src).destinationStation(dst).line(line)
                .estimatedMinutes(mins).baseFare(BigDecimal.valueOf(fare))
                .distanceKm(BigDecimal.valueOf(1)).isActive(true).build();
    }

    @Test
    void dijkstra_directPath() {
        Station a = st(1,"A",false), b = st(2,"B",false), c = st(3,"C",false);
        graph.addEdge(a, b, route(a,b,5,10)); // A->B: 5 min
        graph.addEdge(b, c, route(b,c,5,10)); // B->C: 5 min
        graph.addEdge(a, c, route(a,c,20,20)); // A->C direct: 20 min (longer)

        List<Integer> path = graph.dijkstra(1, 3, Collections.emptyMap());
        assertEquals(List.of(1,2,3), path); // Should pick A->B->C (10min) not A->C (20min)
    }

    @Test
    void dijkstra_noPath_returnsEmpty() {
        Station a = st(1,"A",false), b = st(2,"B",false);
        // No edge between them
        List<Integer> path = graph.dijkstra(1, 2, Collections.emptyMap());
        assertTrue(path.isEmpty());
    }

    @Test
    void dijkstra_congestionAvoided() {
        Station a = st(1,"A",false), b = st(2,"B",false), c = st(3,"C",false);
        graph.addEdge(a, b, route(a,b,5,10));
        graph.addEdge(b, c, route(b,c,5,10));
        graph.addEdge(a, c, route(a,c,11,15)); // Slightly longer direct

        // Station B is highly congested
        Map<Integer,Double> weights = Map.of(2, 2.0);
        List<Integer> path = graph.dijkstra(1, 3, weights);
        // With congestion at B: A->B->C = (5*2 + 5) = 15min vs direct = 11min
        assertEquals(List.of(1,3), path); // Should pick direct
    }
}
