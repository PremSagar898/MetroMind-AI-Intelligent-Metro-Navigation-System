package com.metromind.repository;

import com.metromind.model.AdminLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AdminLogRepository extends JpaRepository<AdminLog, Long> {
    List<AdminLog> findByAdminIdOrderByPerformedAtDesc(Long adminId, Pageable pageable);
    List<AdminLog> findAllByOrderByPerformedAtDesc(Pageable pageable);
}
