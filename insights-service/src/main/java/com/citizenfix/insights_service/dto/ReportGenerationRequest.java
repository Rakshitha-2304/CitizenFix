package com.citizenfix.insights_service.dto;

import com.citizenfix.insights_service.enums.ReportType;
import com.citizenfix.insights_service.enums.TimeRange;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportGenerationRequest {

    @NotNull(message = "Report type is required")
    private ReportType reportType;

    @NotNull(message = "Time range is required")
    private TimeRange timeRange;

    private String customStartDate;  // YYYY-MM-DD
    private String customEndDate;    // YYYY-MM-DD
}
