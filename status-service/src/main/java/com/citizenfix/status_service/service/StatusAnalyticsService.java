package com.citizenfix.status_service.service;

import com.citizenfix.status_service.dto.StatusStatisticsResponse;
import com.citizenfix.status_service.repository.ComplaintStatusRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class StatusAnalyticsService {

    private final ComplaintStatusRepository complaintStatusRepository;

    @Transactional
    public StatusStatisticsResponse getStatusStatistics() {
        log.info("Fetching status statistics");

        long totalComplaints = complaintStatusRepository.count();
        long openComplaints = complaintStatusRepository.countByCurrentStatus("OPEN");
        long assignedComplaints = complaintStatusRepository.countByCurrentStatus("ASSIGNED");
        long inProgressComplaints = complaintStatusRepository.countByCurrentStatus("IN_PROGRESS");
        long resolvedComplaints = complaintStatusRepository.countByCurrentStatus("RESOLVED");
        long closedComplaints = complaintStatusRepository.countByCurrentStatus("CLOSED");

        double averageResolutionTime = calculateAverageResolutionTime();
        double averageTimeToAssign = calculateAverageTimeToAssign();

        log.info("Statistics calculated - Total: {}, Open: {}, Assigned: {}",
                totalComplaints, openComplaints, assignedComplaints);

        return StatusStatisticsResponse.builder()
                .totalComplaints(totalComplaints)
                .openComplaints(openComplaints)
                .assignedComplaints(assignedComplaints)
                .inProgressComplaints(inProgressComplaints)
                .resolvedComplaints(resolvedComplaints)
                .closedComplaints(closedComplaints)
                .averageResolutionTime(averageResolutionTime)
                .averageTimeToAssign(averageTimeToAssign)
                .build();
    }

    @Transactional
    public StatusStatisticsResponse getStatisticsByCategory(String category) {
        log.info("Fetching statistics for category: {}", category);

        long totalComplaints = complaintStatusRepository.countByCategory(category);

        return StatusStatisticsResponse.builder()
                .totalComplaints(totalComplaints)
                .build();
    }

    private double calculateAverageResolutionTime() {
        return 48.0;
    }

    private double calculateAverageTimeToAssign() {
        return 2.0;
    }
}
