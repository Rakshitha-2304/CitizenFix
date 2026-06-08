package com.citizenfix.insights_service.service;

import com.citizenfix.insights_service.dto.ReportGenerationRequest;
import com.citizenfix.insights_service.dto.ReportResponse;
import com.citizenfix.insights_service.enums.ReportType;
import com.citizenfix.insights_service.exception.AnalyticsException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReportService {

    /**
     * Generate report
     */
    @Transactional
    public ReportResponse generateReport(ReportGenerationRequest request) {
        log.info("Generating report of type: {}", request.getReportType());

        try {
            String reportTitle = generateReportTitle(request.getReportType());
            String reportId = UUID.randomUUID().toString();
            String downloadUrl = "/api/v1/insights/reports/" + reportId + "/download";

            return ReportResponse.builder()
                    .id(Long.parseLong(reportId.substring(0, 8), 16))
                    .reportType(request.getReportType())
                    .title(reportTitle)
                    .summary("Report generated successfully")
                    .content("{}")
                    .downloadUrl(downloadUrl)
                    .generatedAt(LocalDateTime.now())
                    .build();
        } catch (Exception ex) {
            log.error("Failed to generate report: {}", ex.getMessage());
            throw AnalyticsException.reportGenerationFailed(ex.getMessage());
        }
    }

    /**
     * Generate report title based on type
     */
    private String generateReportTitle(ReportType reportType) {
        return switch (reportType) {
            case DAILY_SUMMARY -> "Daily Summary Report";
            case WEEKLY_REPORT -> "Weekly Performance Report";
            case MONTHLY_REPORT -> "Monthly Analysis Report";
            case CATEGORY_ANALYSIS -> "Category-wise Analysis Report";
            case PERFORMANCE_REVIEW -> "Official Performance Review";
            case ESCALATION_ANALYSIS -> "Escalation Trends Report";
            case CUSTOM -> "Custom Report";
        };
    }
}