package com.metromind.repository;

import com.metromind.model.Trip;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {

    List<Trip> findByUserIdOrderByTripTimeDesc(Long userId, Pageable pageable);

    @Query("SELECT t.sourceStation.name, t.destinationStation.name, COUNT(t) as cnt " +
           "FROM Trip t GROUP BY t.sourceStation, t.destinationStation ORDER BY cnt DESC")
    List<Object[]> findMostUsedRoutes(Pageable pageable);

    @Query("SELECT HOUR(t.tripTime) as hr, COUNT(t) as cnt " +
           "FROM Trip t GROUP BY hr ORDER BY hr")
    List<Object[]> findTripsByHour();

    @Query("SELECT COUNT(t) FROM Trip t WHERE t.user.id = :userId")
    Long countByUserId(Long userId);
}
