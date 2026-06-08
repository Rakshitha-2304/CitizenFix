package com.citizenfix.insights_service.service;

import com.citizenfix.insights_service.client.ComplaintServiceClient;
import com.citizenfix.insights_service.client.EscalationServiceClient;
import com.citizenfix.insights_service.client.StatusServiceClient;
import com.citizenfix.insights_service.dto.CategoryAnalyticsResponse;
import com.citizenfix.insights_service.dto.DashboardMetricsResponse;
import com.citizenfix.insights_service.mapper.InsightsMapper;
import com.citizenfix.insights_service.model.InsightSnapshot;
import com.citizenfix.insights_service.repository.InsightSnapshotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class InsightsService {

    private final InsightSnapshotRepository insightSnapshotRepository;
    private final InsightsMapper insightsMapper;
    private final ComplaintServiceClient complaintServiceClient;
    private final StatusServiceClient statusServiceClient;
    private final EscalationServiceClient escalationServiceClient;

    /**
     * Get current dashboard metrics from the latest snapshot
     * @return DashboardMetricsResponse containing summary statistics
     */
    @Transactional(readOnly = true)
    public DashboardMetricsResponse getDashboardMetrics() {
        log.info("Fetching dashboard metrics");

        InsightSnapshot snapshot = insightSnapshotRepository.findLatestSnapshot()
                .orElseGet(() -> {
                    log.warn("No snapshot found, creating placeholder");
                    return InsightSnapshot.builder()
                            .totalComplaints(0L)
                            .openComplaints(0L)
                            .assignedComplaints(0L)
                            .inProgressComplaints(0L)
                            .resolvedComplaints(0L)
                            .closedComplaints(0L)
                            .escalatedComplaints(0L)
                            .resolutionRate(0.0)
                            .build();
                });

        return insightsMapper.snapshotToDashboardResponse(snapshot);
    }

    /**
     * Get category-wise analytics for predefined categories
     * @return List of CategoryAnalyticsResponse
     */
    @Transactional(readOnly = true)
    public List<CategoryAnalyticsResponse> getCategoryAnalytics() {
        log.info("Fetching category analytics");

        List<CategoryAnalyticsResponse> categories = new ArrayList<>();

        // Predefined categories: ROADS, LIGHTS, WATER, GARBAGE, SEWERAGE, PARKS, OTHER
        String[] categoryList = {"ROADS", "LIGHTS", "WATER", "GARBAGE", "SEWERAGE", "PARKS", "OTHER"};

        for (String category : categoryList) {
            CategoryAnalyticsResponse response = CategoryAnalyticsResponse.builder()
                    .category(category)
                    .totalComplaints(0L)
                    .resolvedComplaints(0L)
                    .pendingComplaints(0L)
                    .escalatedComplaints(0L)
                    .resolutionRate(0.0)
                    .averageResolutionTime(0.0)
                    .build();

            categories.add(response);
        }

        return categories;
    }

    /**
     * Capture current metrics as a snapshot by calling other microservices.
     * This method fetches data from Complaint, Status, and Escalation services.
     */
    @Transactional
    public void captureMetricsSnapshot() {
        log.info("Capturing metrics snapshot");

        try {
            // Fetch raw data from other microservices via Feign Clients
            var complaintResponse = complaintServiceClient.getAllComplaints();
            var statusResponse = statusServiceClient.getStatusStatistics();
            var escalationResponse = escalationServiceClient.getAllEscalations();

            // Create a new snapshot with the captured data
            InsightSnapshot snapshot = InsightSnapshot.builder()
                    .totalComplaints(0L) // TODO: Parse counts from responses
                    .openComplaints(0L)
                    .assignedComplaints(0L)
                    .inProgressComplaints(0L)
                    .resolvedComplaints(0L)
                    .closedComplaints(0L)
                    .escalatedComplaints(0L)
                    .resolutionRate(0.0)
                    .build();

            insightSnapshotRepository.save(snapshot);
            log.info("Metrics snapshot captured successfully");
        } catch (Exception ex) {
            log.error("Failed to capture metrics snapshot: {}", ex.getMessage());
        }
    }
}