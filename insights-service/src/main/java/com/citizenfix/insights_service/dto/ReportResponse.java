package com.citizenfix.insights_service.dto;

import com.citizenfix.insights_service.enums.ReportType;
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
public class ReportResponse {

    private Long id;
    private ReportType reportType;
    private String title;
    private String summary;
    private String content;  // JSON content
    private String downloadUrl;

    private LocalDateTime generatedAt;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
}