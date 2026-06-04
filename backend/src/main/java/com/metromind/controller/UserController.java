package com.metromind.controller;

import com.metromind.dto.response.ApiResponse;
import com.metromind.model.*;
import com.metromind.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<User>> profile(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.ok(user));
    }

    @GetMapping("/trips")
    public ResponseEntity<ApiResponse<List<Trip>>> trips(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getTripHistory(user.getId(), page)));
    }

    @GetMapping("/favorites")
    public ResponseEntity<ApiResponse<List<Favorite>>> favorites(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getFavorites(user.getId())));
    }

    @PostMapping("/favorites")
    public ResponseEntity<ApiResponse<Favorite>> addFavorite(
            @AuthenticationPrincipal User user,
            @RequestBody Map<String, Object> body) {
        Integer srcId = (Integer) body.get("sourceStationId");
        Integer dstId = (Integer) body.get("destStationId");
        String label  = (String)  body.get("label");
        return ResponseEntity.ok(ApiResponse.ok("Favorite added",
                userService.addFavorite(user.getId(), srcId, dstId, label)));
    }

    @DeleteMapping("/favorites/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteFavorite(
            @AuthenticationPrincipal User user,
            @PathVariable Integer id) {
        userService.deleteFavorite(user.getId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Favorite removed", null));
    }

    @GetMapping("/notifications")
    public ResponseEntity<ApiResponse<List<Notification>>> notifications(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getNotifications(user.getId())));
    }

    @PatchMapping("/notifications/{id}/read")
    public ResponseEntity<ApiResponse<Void>> markRead(@PathVariable Long id) {
        userService.markNotificationRead(id);
        return ResponseEntity.ok(ApiResponse.ok("Marked as read", null));
    }

    @GetMapping("/notifications/unread-count")
    public ResponseEntity<ApiResponse<Long>> unreadCount(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getUnreadCount(user.getId())));
    }

    @PatchMapping("/profile")
    public ResponseEntity<ApiResponse<Void>> updateProfile(
            @AuthenticationPrincipal User user,
            @RequestBody Map<String, String> body) {
        userService.updateProfile(user.getId(), body.get("name"), body.get("phone"));
        return ResponseEntity.ok(ApiResponse.ok("Profile updated", null));
    }
}

// Note: this block intentionally left — patch is added via str_replace below
