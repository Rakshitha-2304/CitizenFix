package com.citizenfix.insights_service.controller;

import com.citizenfix.insights_service.dto.*;
import com.citizenfix.insights_service.service.AnalyticsService;
import com.citizenfix.insights_service.service.InsightsService;
import com.citizenfix.insights_service.service.ReportService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@DisplayName("Insights Controller Tests")
public class InsightsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InsightsService insightsService;

    @MockitoBean
    private AnalyticsService analyticsService;

    @MockitoBean
    private ReportService reportService;

    @Autowired
    private ObjectMapper objectMapper;

    private DashboardMetricsResponse dashboardResponse;
    private ReportGenerationRequest reportRequest;

    @BeforeEach
    void setUp() {
        dashboardResponse = DashboardMetricsResponse.builder()
                .totalComplaints(100L)
                .openComplaints(20L)
                .resolvedComplaints(70L)
                .resolutionRate(70.0)
                .escalatedComplaints(5L)
                .lastUpdated(LocalDateTime.now())
                .build();

        reportRequest = ReportGenerationRequest.builder()
                .reportType(com.citizenfix.insights_service.enums.ReportType.MONTHLY_REPORT)
                .timeRange(com.citizenfix.insights_service.enums.TimeRange.LAST_30_DAYS)
                .build();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should get dashboard metrics successfully")
    void testGetDashboard_Success() throws Exception {
        when(insightsService.getDashboardMetrics())
                .thenReturn(dashboardResponse);

        mockMvc.perform(get("/api/v1/insights/dashboard")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalComplaints").value(100L))
                .andExpect(jsonPath("$.resolutionRate").value(70.0));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should get category analytics successfully")
    void testGetCategoryAnalytics_Success() throws Exception {
        when(insightsService.getCategoryAnalytics())
                .thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/v1/insights/category-analytics")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should get trend analytics successfully")
    void testGetTrendAnalytics_Success() throws Exception {
        TrendAnalyticsResponse trendResponse = TrendAnalyticsResponse.builder()
                .period("LAST_30_DAYS")
                .data(new ArrayList<>())
                .build();

        when(analyticsService.getTrendAnalytics(any()))
                .thenReturn(trendResponse);

        mockMvc.perform(get("/api/v1/insights/trends?timeRange=LAST_30_DAYS")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.period").value("LAST_30_DAYS"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should generate report successfully")
    void testGenerateReport_Success() throws Exception {
        ReportResponse reportResponse = ReportResponse.builder()
                .id(1L)
                .title("Monthly Analysis Report")
                .generatedAt(LocalDateTime.now())
                .build();

        when(reportService.generateReport(any()))
                .thenReturn(reportResponse);

        mockMvc.perform(post("/api/v1/insights/reports/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reportRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Monthly Analysis Report"));
    }

/*
    @Test
    void testGetDashboard_Unauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/insights/dashboard")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
*/

    @Test
    void testHealth() throws Exception {
        mockMvc.perform(get("/api/v1/insights/health")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Insights Service is running"));
    }
}