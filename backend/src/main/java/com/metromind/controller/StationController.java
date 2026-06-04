package com.metromind.controller;

import com.metromind.dto.response.ApiResponse;
import com.metromind.model.Station;
import com.metromind.service.StationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/stations")
@RequiredArgsConstructor
public class StationController {

    private final StationService stationService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Station>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(stationService.getAllStations()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Station>> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(ApiResponse.ok(stationService.getById(id)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Station>>> search(@RequestParam String q) {
        return ResponseEntity.ok(ApiResponse.ok(stationService.search(q)));
    }

    @GetMapping("/line/{lineId}")
    public ResponseEntity<ApiResponse<List<Station>>> byLine(@PathVariable Integer lineId) {
        return ResponseEntity.ok(ApiResponse.ok(stationService.getByLine(lineId)));
    }

    @GetMapping("/interchanges")
    public ResponseEntity<ApiResponse<List<Station>>> interchanges() {
        return ResponseEntity.ok(ApiResponse.ok(stationService.getInterchanges()));
    }
}
