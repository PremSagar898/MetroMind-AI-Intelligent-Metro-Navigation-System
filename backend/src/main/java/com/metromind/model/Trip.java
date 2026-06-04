package com.metromind.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "trips")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "source_station_id", nullable = false)
    private Station sourceStation;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "destination_station_id", nullable = false)
    private Station destinationStation;

    @Column(name = "path_taken", columnDefinition = "TEXT")
    private String pathTaken;

    @Column(name = "fare_charged", precision = 6, scale = 2)
    private BigDecimal fareCharged;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Enumerated(EnumType.STRING)
    @Column(name = "congestion_level")
    @Builder.Default
    private CongestionLevel congestionLevel = CongestionLevel.LOW;

    @Column(name = "trip_time")
    private LocalDateTime tripTime;

    @PrePersist
    protected void onCreate() {
        if (tripTime == null) tripTime = LocalDateTime.now();
    }

    public enum CongestionLevel { LOW, MEDIUM, HIGH }
}
