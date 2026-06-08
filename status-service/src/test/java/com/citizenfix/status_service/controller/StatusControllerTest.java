package com.citizenfix.status_service.controller;

import com.citizenfix.status_service.dto.StatusListResponse;
import com.citizenfix.status_service.dto.StatusResponse;
import com.citizenfix.status_service.dto.StatusUpdateRequest;
import com.citizenfix.status_service.enums.StatusChangeReason;
import com.citizenfix.status_service.service.StatusAnalyticsService;
import com.citizenfix.status_service.service.StatusService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class StatusControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StatusService statusService;

    @MockitoBean
    private StatusAnalyticsService analyticsService;

    @Autowired
    private ObjectMapper objectMapper;

    private StatusResponse testResponse;

    @BeforeEach
    void setUp() {
        testResponse = StatusResponse.builder()
                .id(1L)
                .complaintId(1L)
                .currentStatus("OPEN")
                .category("ROADS")
                .priority("HIGH")
                .citizenId(1L)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @WithMockUser(roles = "CITIZEN")
    void testGetStatusByComplaintId_Success() throws Exception {
        when(statusService.getStatusByComplaintId(1L))
                .thenReturn(testResponse);

        mockMvc.perform(get("/api/v1/statuses/complaint/1")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "CITIZEN")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.complaintId").value(1L))
                .andExpect(jsonPath("$.currentStatus").value("OPEN"));

        verify(statusService, times(1)).getStatusByComplaintId(1L);
    }

    @Test
    @WithMockUser(roles = "CITIZEN")
    void testGetStatusById_Success() throws Exception {
        when(statusService.getStatusById(1L))
                .thenReturn(testResponse);

        mockMvc.perform(get("/api/v1/statuses/1")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "CITIZEN")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.currentStatus").value("OPEN"));

        verify(statusService, times(1)).getStatusById(1L);
    }

    @Test
    @WithMockUser(roles = "CITIZEN")
    void testGetMyStatuses_Success() throws Exception {
        StatusListResponse listResponse = StatusListResponse.builder()
                .statuses(List.of(testResponse))
                .totalElements(1)
                .totalPages(1)
                .build();

        when(statusService.getMyStatuses(any(), anyInt(), anyInt()))
                .thenReturn(listResponse);

        mockMvc.perform(get("/api/v1/statuses/my-statuses")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "CITIZEN")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statuses[0].complaintId").value(1L));

        verify(statusService, times(1)).getMyStatuses(any(), anyInt(), anyInt());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateStatus_Success() throws Exception {
        StatusUpdateRequest request = StatusUpdateRequest.builder()
                .newStatus("ASSIGNED")
                .reason(StatusChangeReason.MANUAL_ASSIGNED)
                .remarks("Manual assignment")
                .build();

        testResponse.setCurrentStatus("ASSIGNED");

        when(statusService.updateStatus(
                eq(1L), any(StatusUpdateRequest.class), any(), anyString()))
                .thenReturn(testResponse);

        mockMvc.perform(put("/api/v1/statuses/complaint/1")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentStatus").value("ASSIGNED"));

        verify(statusService, times(1))
                .updateStatus(eq(1L), any(StatusUpdateRequest.class), any(), anyString());
    }

    @Test
    void testGetStatusByComplaintId_Unauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/statuses/complaint/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "CITIZEN")
    void testUpdateStatus_Forbidden() throws Exception {
        StatusUpdateRequest request = StatusUpdateRequest.builder()
                .newStatus("ASSIGNED")
                .reason(StatusChangeReason.MANUAL_ASSIGNED)
                .build();

        mockMvc.perform(put("/api/v1/statuses/complaint/1")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "CITIZEN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testHealth() throws Exception {
        mockMvc.perform(get("/api/v1/statuses/health")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Status Service is running"));
    }
}
