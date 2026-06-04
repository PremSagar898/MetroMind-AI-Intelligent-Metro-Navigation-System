package com.metromind.repository;

import com.metromind.model.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Integer> {
    List<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<Favorite> findByUserIdAndSourceStationIdAndDestStationId(
            Long userId, Integer sourceId, Integer destId);
    void deleteByUserIdAndId(Long userId, Integer id);
}
