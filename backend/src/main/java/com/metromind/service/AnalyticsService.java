package com.metromind.service;

import com.metromind.repository.TripRepository;
import com.metromind.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    private final TripRepository tripRepository;
    private final UserRepository userRepository;

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalTrips", tripRepository.count());
        stats.put("totalUsers", userRepository.count());
        stats.put("topRoutes", getTopRoutes());
        stats.put("tripsByHour", getTripsByHour());
        return stats;
    }

    public List<Map<String, Object>> getTopRoutes() {
        List<Object[]> raw = tripRepository.findMostUsedRoutes(PageRequest.of(0, 10));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : raw) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("source", row[0]);
            entry.put("destination", row[1]);
            entry.put("count", row[2]);
            result.add(entry);
        }
        return result;
    }

    public List<Map<String, Object>> getTripsByHour() {
        List<Object[]> raw = tripRepository.findTripsByHour();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : raw) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("hour", row[0]);
            entry.put("count", row[1]);
            result.add(entry);
        }
        return result;
    }
}
