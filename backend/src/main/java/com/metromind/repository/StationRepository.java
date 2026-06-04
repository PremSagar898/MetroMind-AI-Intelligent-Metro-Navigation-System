package com.metromind.repository;

import com.metromind.model.Station;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StationRepository extends JpaRepository<Station, Integer> {
    List<Station> findByIsActiveTrueOrderByName();
    Optional<Station> findByCode(String code);
    List<Station> findByLineIdAndIsActiveTrue(Integer lineId);
    List<Station> findByIsInterchangeTrue();

    @Query("SELECT s FROM Station s WHERE s.isActive = true AND " +
           "LOWER(s.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Station> searchByName(String query);
}
