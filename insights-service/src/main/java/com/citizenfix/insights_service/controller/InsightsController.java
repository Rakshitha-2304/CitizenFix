package com.citizenfix.insights_service.controller;

import com.citizenfix.insights_service.dto.*;
import com.citizenfix.insights_service.enums.TimeRange;
import com.citizenfix.insights_service.service.AnalyticsService;
import com.citizenfix.insights_service.service.InsightsService;
import com.citizenfix.insights_service.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/insights")
@Slf4j
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class InsightsController {

    private final InsightsService insightsService;
    private final AnalyticsService analyticsService;
    private final ReportService reportService;

    // ======================== DASHBOARD ========================

    /**
     * Get dashboard metrics (ADMIN, OFFICIAL)
     * GET /api/v1/insights/dashboard
     * @return ResponseEntity containing dashboard metrics
     */
    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OFFICIAL')")
    public ResponseEntity<DashboardMetricsResponse> getDashboard() {
        log.info("Get dashboard metrics request");

        DashboardMetricsResponse response = insightsService.getDashboardMetrics();
        return ResponseEntity.ok(response);
    }

    /**
     * Get category-wise analytics (ADMIN)
     * GET /api/v1/insights/category-analytics
     * @return ResponseEntity containing a list of category analytics
     */
    @GetMapping("/category-analytics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CategoryAnalyticsResponse>> getCategoryAnalytics() {
        log.info("Get category analytics request");

        List<CategoryAnalyticsResponse> response = insightsService.getCategoryAnalytics();
        return ResponseEntity.ok(response);
    }

    /**
     * Get trend analytics (ADMIN)
     * GET /api/v1/insights/trends?timeRange=LAST_30_DAYS
     * @param timeRange The time range for trends (e.g., LAST_7_DAYS, LAST_30_DAYS)
     * @return ResponseEntity containing trend analytics
     */
    @GetMapping("/trends")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TrendAnalyticsResponse> getTrendAnalytics(
            @RequestParam(defaultValue = "LAST_30_DAYS") String timeRange) {

        log.info("Get trend analytics request for: {}", timeRange);

        TimeRange range = TimeRange.valueOf(timeRange.toUpperCase());
        TrendAnalyticsResponse response = analyticsService.getTrendAnalytics(range);
        return ResponseEntity.ok(response);
    }

    /**
     * Get performance metrics (ADMIN)
     * GET /api/v1/insights/performance
     * @return ResponseEntity containing performance metrics
     */
    @GetMapping("/performance")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PerformanceMetricsResponse> getPerformanceMetrics() {
        log.info("Get performance metrics request");

        PerformanceMetricsResponse response = analyticsService.getPerformanceMetrics();
        return ResponseEntity.ok(response);
    }

    /**
     * Generate a new report based on the request (ADMIN)
     * POST /api/v1/insights/reports/generate
     * @param request The report generation request details
     * @return ResponseEntity containing the generated report response
     */
    @PostMapping("/reports/generate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ReportResponse> generateReport(
            @Valid @RequestBody ReportGenerationRequest request) {

        log.info("Generate report request: {}", request.getReportType());

        ReportResponse response = reportService.generateReport(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Health check endpoint to verify if the service is up
     * GET /api/v1/insights/health
     * @return ResponseEntity with service status
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        log.info("Health check request");
        return ResponseEntity.ok("Insights Service is running");
    }
}