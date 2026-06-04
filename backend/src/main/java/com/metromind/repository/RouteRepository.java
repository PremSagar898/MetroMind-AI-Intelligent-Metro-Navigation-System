package com.metromind.repository;

import com.metromind.model.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RouteRepository extends JpaRepository<Route, Integer> {
    List<Route> findByIsActiveTrue();

    @Query("SELECT r FROM Route r WHERE r.isActive = true AND " +
           "r.sourceStation.id = :stationId")
    List<Route> findActiveRoutesBySource(Integer stationId);

    @Query("SELECT r FROM Route r WHERE r.isActive = true AND " +
           "(r.sourceStation.id = :stationId OR r.destinationStation.id = :stationId)")
    List<Route> findActiveRoutesByStation(Integer stationId);
}
