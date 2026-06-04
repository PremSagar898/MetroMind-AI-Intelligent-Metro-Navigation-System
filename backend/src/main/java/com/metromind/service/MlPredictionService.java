package com.metromind.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class MlPredictionService {

    private final WebClient mlWebClient;

    /**
     * Gets congestion weight for each station.
     * Weight > 1.0 means congested — Dijkstra will prefer less congested paths.
     */
    public Map<Integer, Double> getCongestionWeights() {
        try {
            int hour = LocalDateTime.now().getHour();
            int dayOfWeek = LocalDateTime.now().getDayOfWeek().getValue();

            MlCongestionResponse response = mlWebClient.post()
                    .uri("/predict/congestion")
                    .bodyValue(Map.of("hour", hour, "day_of_week", dayOfWeek))
                    .retrieve()
                    .bodyToMono(MlCongestionResponse.class)
                    .timeout(java.time.Duration.ofSeconds(3))
                    .block();

            if (response != null && response.weights() != null) {
                return response.weights();
            }
        } catch (Exception e) {
            log.warn("ML service unavailable, using default weights: {}", e.getMessage());
        }
        // Fallback: all weights = 1.0 (no congestion adjustment)
        return new HashMap<>();
    }

    public double getAverageDelayProbability(List<Integer> stationIds) {
        try {
            int hour = LocalDateTime.now().getHour();
            MlDelayResponse response = mlWebClient.post()
                    .uri("/predict/delay")
                    .bodyValue(Map.of("station_ids", stationIds, "hour", hour))
                    .retrieve()
                    .bodyToMono(MlDelayResponse.class)
                    .timeout(java.time.Duration.ofSeconds(3))
                    .block();

            if (response != null) return response.delayProbability();
        } catch (Exception e) {
            log.warn("ML delay prediction unavailable: {}", e.getMessage());
        }
        return 0.1; // default 10% delay probability
    }

    // Inner response records
    public record MlCongestionResponse(Map<Integer, Double> weights) {}
    public record MlDelayResponse(double delayProbability, String level) {}
}
