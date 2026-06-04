package com.metromind.config;

import com.metromind.model.MetroLine;
import com.metromind.model.Route;
import com.metromind.model.Station;
import com.metromind.repository.MetroLineRepository;
import com.metromind.repository.RouteRepository;
import com.metromind.repository.StationRepository;
import com.metromind.service.RouteService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Seeds bidirectional routes between consecutive stations on each metro line.
 * Runs once at startup. Skips if routes already exist.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements ApplicationRunner {

    private final StationRepository  stationRepository;
    private final RouteRepository    routeRepository;
    private final MetroLineRepository metroLineRepository;
    private final RouteService       routeService;

    // Red Line station codes in order (Miyapur → LB Nagar)
    private static final String[] RED_LINE = {
        "MYP","JNT","KPH","KUK","BAL","MOS","BHN","ERR","ESI","SRN",
        "AMP","PNJ","IRM","KHB","LKP","ASM","NAM","GDB","OSM","MGB",
        "MLP","NMK","MSR","DLK","CHP","VIM","LBN"
    };

    // Blue Line station codes in order (Nagole → Raidurg)
    private static final String[] BLUE_LINE = {
        "NGL","UPL","STD","NGR","HBS","TRN","MTG","SCE","PRD","SCW",
        "GDH","MSB","RTC","CKD","NRG","SLB","KOT","MGB2","AMP2",
        "JHR","PDT","MDH","DRG","HTC","RDG"
    };

    // Green Line station codes in order (JBS → MGBS)
    private static final String[] GREEN_LINE = {
        "JBS","SCW2","GDH2","MSB2","RTC2","CKD2","NRG2","SLB2","MGB3"
    };

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (routeRepository.count() > 0) {
            log.info("Routes already seeded ({} routes). Rebuilding graph...", routeRepository.count());
            routeService.buildGraph();
            return;
        }

        log.info("Seeding metro routes...");
        seedLine(RED_LINE,   1, BigDecimal.valueOf(10.00));
        seedLine(BLUE_LINE,  2, BigDecimal.valueOf(10.00));
        seedLine(GREEN_LINE, 3, BigDecimal.valueOf(10.00));

        log.info("Seeded {} routes. Building graph...", routeRepository.count());
        routeService.buildGraph();
    }

    private void seedLine(String[] codes, int lineId, BigDecimal startFare) {
        Optional<MetroLine> lineOpt = metroLineRepository.findById(lineId);
        if (lineOpt.isEmpty()) {
            log.warn("Metro line {} not found, skipping", lineId);
            return;
        }
        MetroLine line = lineOpt.get();

        for (int i = 0; i < codes.length - 1; i++) {
            Optional<Station> srcOpt = stationRepository.findByCode(codes[i]);
            Optional<Station> dstOpt = stationRepository.findByCode(codes[i + 1]);

            if (srcOpt.isEmpty() || dstOpt.isEmpty()) {
                log.warn("Station not found: {} or {}", codes[i], codes[i + 1]);
                continue;
            }

            Station src = srcOpt.get();
            Station dst = dstOpt.get();

            // Fare: ₹10 base + ₹2 per stop
            BigDecimal fare = startFare.add(BigDecimal.valueOf(i * 2L));

            // Forward route
            routeRepository.save(Route.builder()
                    .sourceStation(src)
                    .destinationStation(dst)
                    .line(line)
                    .distanceKm(BigDecimal.valueOf(1.5 + (i % 3) * 0.5))
                    .estimatedMinutes(2 + (i % 2))
                    .baseFare(fare)
                    .isActive(true)
                    .build());

            // Reverse route (metro runs both ways)
            routeRepository.save(Route.builder()
                    .sourceStation(dst)
                    .destinationStation(src)
                    .line(line)
                    .distanceKm(BigDecimal.valueOf(1.5 + (i % 3) * 0.5))
                    .estimatedMinutes(2 + (i % 2))
                    .baseFare(fare)
                    .isActive(true)
                    .build());
        }
    }
}
