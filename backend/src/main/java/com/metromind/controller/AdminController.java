package com.metromind.controller;

import com.metromind.dto.response.ApiResponse;
import com.metromind.model.*;
import com.metromind.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final StationService stationService;
    private final UserService    userService;
    private final AdminService   adminService;
    private final AnalyticsService analyticsService;

    // ---- Stations ----
    @GetMapping("/stations")
    public ResponseEntity<ApiResponse<List<Station>>> getAllStations() {
        return ResponseEntity.ok(ApiResponse.ok(stationService.getAllStations()));
    }

    @PutMapping("/stations/{id}/delay")
    public ResponseEntity<ApiResponse<Void>> setDelay(
            @PathVariable Integer id,
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal User admin) {
        Integer minutes = (Integer) body.get("delayMinutes");
        String message  = (String)  body.get("message");
        stationService.setDelay(id, minutes, message);
        adminService.log(admin.getId(), "SET_DELAY", "Station", id,
                "Delay=" + minutes + "min: " + message);
        return ResponseEntity.ok(ApiResponse.ok("Delay set", null));
    }

    @PutMapping("/stations/{id}/activate")
    public ResponseEntity<ApiResponse<Void>> toggleStation(
            @PathVariable Integer id,
            @AuthenticationPrincipal User admin) {
        Station s = stationService.getById(id);
        s.setIsActive(!s.getIsActive());
        stationService.save(s);
        adminService.log(admin.getId(), "TOGGLE_STATION", "Station", id, "Active=" + s.getIsActive());
        return ResponseEntity.ok(ApiResponse.ok("Station updated", null));
    }

    // ---- Users ----
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.ok(userService.getAllUsers()));
    }

    @PatchMapping("/users/{id}/toggle")
    public ResponseEntity<ApiResponse<Void>> toggleUser(
            @PathVariable Long id,
            @AuthenticationPrincipal User admin) {
        userService.toggleUserActive(id);
        adminService.log(admin.getId(), "TOGGLE_USER", "User", id.intValue(), "Toggled active");
        return ResponseEntity.ok(ApiResponse.ok("User updated", null));
    }

    // ---- Broadcast ----
    @PostMapping("/broadcast")
    public ResponseEntity<ApiResponse<Void>> broadcast(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal User admin) {
        adminService.broadcastNotification(
                body.get("title"), body.get("message"),
                Notification.NotificationType.ALERT);
        adminService.log(admin.getId(), "BROADCAST", "Notification", null, body.get("title"));
        return ResponseEntity.ok(ApiResponse.ok("Broadcast sent", null));
    }

    // ---- Analytics ----
    @GetMapping("/analytics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> analytics() {
        return ResponseEntity.ok(ApiResponse.ok(analyticsService.getDashboardStats()));
    }

    @GetMapping("/analytics/top-routes")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> topRoutes() {
        return ResponseEntity.ok(ApiResponse.ok(analyticsService.getTopRoutes()));
    }

    @GetMapping("/analytics/trips-by-hour")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> tripsByHour() {
        return ResponseEntity.ok(ApiResponse.ok(analyticsService.getTripsByHour()));
    }

    // ---- Logs ----
    @GetMapping("/logs")
    public ResponseEntity<ApiResponse<List<AdminLog>>> logs() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getRecentLogs()));
    }
}
