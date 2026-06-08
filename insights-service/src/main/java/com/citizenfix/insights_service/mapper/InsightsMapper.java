package com.citizenfix.insights_service.mapper;

import com.citizenfix.insights_service.dto.DashboardMetricsResponse;
import com.citizenfix.insights_service.model.InsightSnapshot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InsightsMapper {

    public DashboardMetricsResponse snapshotToDashboardResponse(InsightSnapshot snapshot) {
        if (snapshot == null) {
            return null;
        }

        long total = snapshot.getTotalComplaints();
        long resolved = snapshot.getResolvedComplaints();

        double resolutionRate = total > 0 ? (resolved * 100.0 / total) : 0;
        double escalationRate = total > 0 ?
                (snapshot.getEscalatedComplaints() * 100.0 / total) : 0;

        return DashboardMetricsResponse.builder()
                .totalComplaints(snapshot.getTotalComplaints())
                .openComplaints(snapshot.getOpenComplaints())
                .assignedComplaints(snapshot.getAssignedComplaints())
                .inProgressComplaints(snapshot.getInProgressComplaints())
                .resolvedComplaints(snapshot.getResolvedComplaints())
                .closedComplaints(snapshot.getClosedComplaints())
                .escalatedComplaints(snapshot.getEscalatedComplaints())
                .resolutionRate(resolutionRate)
                .escalationRate(escalationRate)
                .averageResolutionTime(snapshot.getAverageResolutionTime())
                .averageResponseTime(snapshot.getAverageResponseTime())
                .lastUpdated(snapshot.getCapturedAt())
                .build();
    }
}