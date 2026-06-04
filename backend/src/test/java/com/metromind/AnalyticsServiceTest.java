package com.metromind;

import com.metromind.repository.TripRepository;
import com.metromind.repository.UserRepository;
import com.metromind.service.AnalyticsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock TripRepository tripRepository;
    @Mock UserRepository userRepository;
    @InjectMocks AnalyticsService analyticsService;

    @Test
    void getDashboardStats_containsKeys() {
        when(tripRepository.count()).thenReturn(100L);
        when(userRepository.count()).thenReturn(20L);
        when(tripRepository.findMostUsedRoutes(any())).thenReturn(List.of());
        when(tripRepository.findTripsByHour()).thenReturn(List.of());

        Map<String, Object> stats = analyticsService.getDashboardStats();
        assertTrue(stats.containsKey("totalTrips"));
        assertTrue(stats.containsKey("totalUsers"));
        assertEquals(100L, stats.get("totalTrips"));
        assertEquals(20L,  stats.get("totalUsers"));
    }

    @Test
    void getTopRoutes_mapsFields() {
        Object[] row = { "Miyapur", "Ameerpet", 42L };
        when(tripRepository.findMostUsedRoutes(any())).thenReturn(List.of(row));

        List<Map<String, Object>> result = analyticsService.getTopRoutes();
        assertEquals(1, result.size());
        assertEquals("Miyapur",  result.get(0).get("source"));
        assertEquals("Ameerpet", result.get(0).get("destination"));
        assertEquals(42L, result.get(0).get("count"));
    }

    @Test
    void getTripsByHour_mapsHour() {
        Object[] row = { 9, 200L };
        when(tripRepository.findTripsByHour()).thenReturn(List.of(row));

        List<Map<String, Object>> result = analyticsService.getTripsByHour();
        assertEquals(1, result.size());
        assertEquals(9, result.get(0).get("hour"));
        assertEquals(200L, result.get(0).get("count"));
    }
}
