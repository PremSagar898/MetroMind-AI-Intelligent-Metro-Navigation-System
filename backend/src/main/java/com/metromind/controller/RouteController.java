package com.metromind.controller;

import com.metromind.dto.request.RouteSearchRequest;
import com.metromind.dto.response.ApiResponse;
import com.metromind.dto.response.RouteResponse;
import com.metromind.model.User;
import com.metromind.service.RouteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
public class RouteController {

    private final RouteService routeService;

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<RouteResponse>> search(
            @Valid @RequestBody RouteSearchRequest request,
            @AuthenticationPrincipal User user) {

        RouteResponse result = routeService.findRoute(request);

        // Save trip to history if user is authenticated
        if (user != null) {
            routeService.saveTrip(user, request, result);
        }

        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
