package com.metromind.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RouteResponse {
    private List<StepDetail> steps;
    private int totalStops;
    private int totalMinutes;
    private BigDecimal totalFare;
    private int interchanges;
    private String congestionLevel;
    private double delayProbability;
    private String advice;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StepDetail {
        private String stationName;
        private String stationCode;
        private String lineName;
        private String lineColor;
        private boolean isInterchange;
        private int minutesFromStart;
        private BigDecimal fareToHere;
    }
}
