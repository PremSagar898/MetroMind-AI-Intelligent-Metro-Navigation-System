package com.metromind.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "metro_lines")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MetroLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "color_code", nullable = false, length = 10)
    private String colorCode;

    @Column(name = "start_station")
    private String startStation;

    @Column(name = "end_station")
    private String endStation;

    @Column(name = "total_stations")
    private Integer totalStations;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;
}
