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
public class CategoryAnalyticsResponse {

    private String category;
    private long totalComplaints;
    private long resolvedComplaints;
    private long pendingComplaints;
    private long escalatedComplaints;

    private double resolutionRate;
    private double averageResolutionTime;
    private int averagePriority;  // HIGH=3, MEDIUM=2, LOW=1

    private List<CategoryTrendData> trends;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CategoryTrendData {
        private String period;  // Week/Month
        private long count;
        private double resolutionRate;
    }
}