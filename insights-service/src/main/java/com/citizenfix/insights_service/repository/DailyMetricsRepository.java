package com.citizenfix.insights_service.repository;

import com.citizenfix.insights_service.model.DailyMetrics;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface DailyMetricsRepository extends JpaRepository<DailyMetrics, Long> {

    Page<DailyMetrics> findByDateRecordedBetween(
            LocalDate startDate, LocalDate endDate, Pageable pageable);
}