package com.metromind.repository;

import com.metromind.model.MetroLine;
import com.metromind.model.Station;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface MetroLineRepository extends JpaRepository<MetroLine, Integer> {
    List<MetroLine> findByIsActiveTrue();
}
