package com.citizenfix.insights_service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PerformanceMetricsResponse {

    private double overallPerformanceScore;  // 0-100

    private double timelinessScore;
    private double qualityScore;
    private double responsiveScore;

    private double averageResolutionTime;
    private double averageFirstResponseTime;

    private long complaintsByStatus;
    private double escalationRate;

    private List<OfficialPerformance> topPerformers;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OfficialPerformance {
        private Long officialId;
        private String officialName;
        private long complaintsClosed;
        private double satisfactionScore;
        private double averageResolutionTime;
    }
}