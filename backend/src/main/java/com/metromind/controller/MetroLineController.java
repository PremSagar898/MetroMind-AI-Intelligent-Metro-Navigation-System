package com.metromind.controller;

import com.metromind.dto.response.ApiResponse;
import com.metromind.model.MetroLine;
import com.metromind.repository.MetroLineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/metro-lines")
@RequiredArgsConstructor
public class MetroLineController {

    private final MetroLineRepository metroLineRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<MetroLine>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(metroLineRepository.findByIsActiveTrue()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MetroLine>> getById(@PathVariable Integer id) {
        return metroLineRepository.findById(id)
                .map(line -> ResponseEntity.ok(ApiResponse.ok(line)))
                .orElse(ResponseEntity.notFound().build());
    }
}
