package com.citizenfix.insights_service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DashboardMetricsResponse {

    private long totalComplaints;
    private long openComplaints;
    private long assignedComplaints;
    private long inProgressComplaints;
    private long resolvedComplaints;
    private long closedComplaints;
    private long escalatedComplaints;

    private double resolutionRate;
    private double escalationRate;

    private double averageResolutionTime;  // in hours
    private double averageResponseTime;    // in hours

    private LocalDateTime lastUpdated;

    // Percentage changes
    private double openComplaintsChange;
    private double resolvedComplaintsChange;
    private double escalatedComplaintsChange;
}