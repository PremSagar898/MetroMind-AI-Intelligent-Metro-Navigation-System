package com.metromind.service;

import com.metromind.dto.request.RouteSearchRequest;
import com.metromind.dto.response.RouteResponse;
import com.metromind.exception.ResourceNotFoundException;
import com.metromind.model.Route;
import com.metromind.model.Station;
import com.metromind.model.Trip;
import com.metromind.model.User;
import com.metromind.repository.RouteRepository;
import com.metromind.repository.StationRepository;
import com.metromind.repository.TripRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RouteService {

    private final StationRepository  stationRepository;
    private final RouteRepository    routeRepository;
    private final TripRepository     tripRepository;
    private final MetroGraph         metroGraph;
    private final MlPredictionService mlService;

    // Station map loaded at startup for O(1) lookup
    private Map<Integer, Station> stationMap = new HashMap<>();

    @PostConstruct
    public void buildGraph() {
        log.info("Building metro graph...");
        stationMap = stationRepository.findAll().stream()
                .collect(Collectors.toMap(Station::getId, s -> s));

        metroGraph.clear();
        List<Route> routes = routeRepository.findByIsActiveTrue();
        routes.forEach(r -> metroGraph.addEdge(r.getSourceStation(), r.getDestinationStation(), r));
        log.info("Metro graph built: {} stations, {} routes", stationMap.size(), routes.size());
    }

    public RouteResponse findRoute(RouteSearchRequest request) {
        int srcId  = request.getSourceStationId();
        int dstId  = request.getDestinationStationId();

        if (srcId == dstId) {
            throw new IllegalArgumentException("Source and destination must be different");
        }

        Station source = stationRepository.findById(srcId)
                .orElseThrow(() -> new ResourceNotFoundException("Source station not found"));
        Station dest   = stationRepository.findById(dstId)
                .orElseThrow(() -> new ResourceNotFoundException("Destination station not found"));

        // Get ML congestion weights for all stations on potential path
        Map<Integer, Double> congestionWeights = mlService.getCongestionWeights();

        // Run Dijkstra
        List<Integer> path = metroGraph.dijkstra(srcId, dstId, congestionWeights);

        if (path.isEmpty()) {
            throw new ResourceNotFoundException("No route found between " + source.getName()
                    + " and " + dest.getName());
        }

        return buildRouteResponse(path, congestionWeights);
    }

    private RouteResponse buildRouteResponse(List<Integer> path,
                                              Map<Integer, Double> congestionWeights) {
        List<RouteResponse.StepDetail> steps = new ArrayList<>();
        BigDecimal totalFare = BigDecimal.ZERO;
        int totalMinutes     = 0;
        int interchanges     = 0;
        String worstCongestion = "LOW";

        for (int i = 0; i < path.size(); i++) {
            Station s = stationMap.get(path.get(i));
            if (s == null) continue;

            if (i > 0) {
                // Find the direct route between consecutive stations
                Route edge = findEdgeRoute(path.get(i - 1), path.get(i));
                if (edge != null) {
                    totalFare    = totalFare.add(edge.getBaseFare());
                    totalMinutes += edge.getEstimatedMinutes();
                    if (s.getIsInterchange() && i < path.size() - 1) interchanges++;
                }

                double cw = congestionWeights.getOrDefault(s.getId(), 1.0);
                if (cw > 1.4)      worstCongestion = "HIGH";
                else if (cw > 1.15 && !worstCongestion.equals("HIGH")) worstCongestion = "MEDIUM";
            }

            steps.add(RouteResponse.StepDetail.builder()
                    .stationName(s.getName())
                    .stationCode(s.getCode())
                    .lineName(s.getLine().getName())
                    .lineColor(s.getLine().getColorCode())
                    .isInterchange(s.getIsInterchange())
                    .minutesFromStart(totalMinutes)
                    .fareToHere(totalFare.setScale(2, RoundingMode.HALF_UP))
                    .build());
        }

        // Apply minimum fare
        if (totalFare.compareTo(BigDecimal.valueOf(10)) < 0) {
            totalFare = BigDecimal.valueOf(10);
        }

        double delayProb = mlService.getAverageDelayProbability(path);
        String advice = buildAdvice(worstCongestion, delayProb, totalMinutes);

        return RouteResponse.builder()
                .steps(steps)
                .totalStops(path.size() - 1)
                .totalMinutes(totalMinutes)
                .totalFare(totalFare.setScale(2, RoundingMode.HALF_UP))
                .interchanges(interchanges)
                .congestionLevel(worstCongestion)
                .delayProbability(delayProb)
                .advice(advice)
                .build();
    }

    private Route findEdgeRoute(int fromId, int toId) {
        return metroGraph.getAdjacencyList()
                .getOrDefault(fromId, Collections.emptyList())
                .stream()
                .filter(e -> e.neighborId() == toId)
                .map(MetroGraph.Edge::route)
                .findFirst()
                .orElse(null);
    }

    private String buildAdvice(String congestion, double delay, int minutes) {
        if ("HIGH".equals(congestion)) {
            return "High congestion expected. Consider traveling 30 minutes earlier.";
        }
        if (delay > 0.6) {
            return "Delay likely on this route today. Allow extra time.";
        }
        if (minutes > 60) {
            return "Long journey. Check for interchange services at Ameerpet.";
        }
        return "Good time to travel. Expected journey is smooth.";
    }

    public void saveTrip(User user, RouteSearchRequest req, RouteResponse result) {
        Station src  = stationRepository.findById(req.getSourceStationId()).orElse(null);
        Station dest = stationRepository.findById(req.getDestinationStationId()).orElse(null);
        if (src == null || dest == null) return;

        String path = result.getSteps().stream()
                .map(RouteResponse.StepDetail::getStationCode)
                .collect(Collectors.joining(" → "));

        Trip.CongestionLevel level = Trip.CongestionLevel.valueOf(
                result.getCongestionLevel() != null ? result.getCongestionLevel() : "LOW");

        tripRepository.save(Trip.builder()
                .user(user)
                .sourceStation(src)
                .destinationStation(dest)
                .pathTaken(path)
                .fareCharged(result.getTotalFare())
                .durationMinutes(result.getTotalMinutes())
                .congestionLevel(level)
                .build());
    }
}
