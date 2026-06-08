package com.citizenfix.insights_service.repository;

import com.citizenfix.insights_service.model.InsightSnapshot;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface InsightSnapshotRepository extends JpaRepository<InsightSnapshot, Long> {

    Optional<InsightSnapshot> findTopByOrderByIdDesc();

    Page<InsightSnapshot> findByCapturedAtBetween(
            LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    @Query("SELECT i FROM InsightSnapshot i WHERE i.capturedAt = " +
            "(SELECT MAX(i2.capturedAt) FROM InsightSnapshot i2)")
    Optional<InsightSnapshot> findLatestSnapshot();
}