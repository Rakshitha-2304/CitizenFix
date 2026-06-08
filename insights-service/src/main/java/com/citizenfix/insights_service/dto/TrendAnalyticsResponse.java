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
public class TrendAnalyticsResponse {

    private String period;  // WEEKLY, MONTHLY, QUARTERLY
    private List<TrendDataPoint> data;

    private double averageComplaints;
    private double averageResolutionRate;
    private double trend;  // +/- percentage

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TrendDataPoint {
        private String date;  // YYYY-MM-DD
        private long created;
        private long resolved;
        private long escalated;
        private double resolutionRate;
    }
}