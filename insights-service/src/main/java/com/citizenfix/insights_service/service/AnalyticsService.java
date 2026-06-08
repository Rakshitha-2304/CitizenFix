package com.citizenfix.insights_service.service;

import com.citizenfix.insights_service.dto.PerformanceMetricsResponse;
import com.citizenfix.insights_service.dto.TrendAnalyticsResponse;
import com.citizenfix.insights_service.enums.TimeRange;
import com.citizenfix.insights_service.exception.AnalyticsException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class AnalyticsService {

    /**
     * Get trend analytics
     */
    @Transactional(readOnly = true)
    public TrendAnalyticsResponse getTrendAnalytics(TimeRange timeRange) {
        log.info("Fetching trend analytics for period: {}", timeRange);

        try {
            LocalDate now = LocalDate.now();
            LocalDate startDate = getStartDate(timeRange, now);

            List<TrendAnalyticsResponse.TrendDataPoint> trendData = new ArrayList<>();

            // Generate trend data points
            for (LocalDate date = startDate; !date.isAfter(now); date = date.plusDays(1)) {
                TrendAnalyticsResponse.TrendDataPoint point =
                        TrendAnalyticsResponse.TrendDataPoint.builder()
                                .date(date.toString())
                                .created(0L)
                                .resolved(0L)
                                .escalated(0L)
                                .resolutionRate(0.0)
                                .build();

                trendData.add(point);
            }

            return TrendAnalyticsResponse.builder()
                    .period(timeRange.name())
                    .data(trendData)
                    .averageComplaints(0.0)
                    .averageResolutionRate(0.0)
                    .trend(0.0)
                    .build();
        } catch (Exception ex) {
            log.error("Error fetching trend analytics: {}", ex.getMessage());
            throw AnalyticsException.reportGenerationFailed(ex.getMessage());
        }
    }

    /**
     * Get performance metrics
     */
    @Transactional(readOnly = true)
    public PerformanceMetricsResponse getPerformanceMetrics() {
        log.info("Fetching performance metrics");

        return PerformanceMetricsResponse.builder()
                .overallPerformanceScore(0.0)
                .timelinessScore(0.0)
                .qualityScore(0.0)
                .responsiveScore(0.0)
                .averageResolutionTime(0.0)
                .averageFirstResponseTime(0.0)
                .complaintsByStatus(0L)
                .escalationRate(0.0)
                .topPerformers(new ArrayList<>())
                .build();
    }

    /**
     * Get start date based on time range
     */
    private LocalDate getStartDate(TimeRange timeRange, LocalDate now) {
        return switch (timeRange) {
            case LAST_7_DAYS -> now.minusDays(7);
            case LAST_30_DAYS -> now.minusDays(30);
            case LAST_90_DAYS -> now.minusDays(90);
            case THIS_MONTH -> now.withDayOfMonth(1);
            case LAST_MONTH -> now.minusMonths(1).withDayOfMonth(1);
            default -> now.minusDays(7);
        };
    }
}