package com.citizenfix.escalation_service.controller;

import com.citizenfix.escalation_service.dto.EscalationRequest;
import com.citizenfix.escalation_service.dto.EscalationResponse;
import com.citizenfix.escalation_service.dto.ResolveEscalationRequest;
import com.citizenfix.escalation_service.enums.EscalationLevel;
import com.citizenfix.escalation_service.enums.EscalationReason;
import com.citizenfix.escalation_service.enums.EscalationStatus;
import com.citizenfix.escalation_service.service.EscalationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Escalation Controller Tests")
public class EscalationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EscalationService escalationService;

    @Autowired
    private ObjectMapper objectMapper;

    private EscalationResponse testResponse;
    private EscalationRequest testRequest;

    @BeforeEach
    void setUp() {
        testResponse = EscalationResponse.builder()
                .id(1L)
                .complaintId(1L)
                .escalationLevel(EscalationLevel.LEVEL_1)
                .reason(EscalationReason.STUCK_COMPLAINT)
                .status(EscalationStatus.PENDING)
                .escalatedBy(1L)
                .description("Complaint stuck for 24 hours")
                .escalatedAt(LocalDateTime.now())
                .build();

        testRequest = EscalationRequest.builder()
                .complaintId(1L)
                .escalationLevel(EscalationLevel.LEVEL_1)
                .reason(EscalationReason.STUCK_COMPLAINT)
                .description("Complaint stuck for 24 hours")
                .build();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should create escalation successfully")
    void testCreateEscalation_Success() throws Exception {
        when(escalationService.createEscalation(any(EscalationRequest.class), anyLong()))
                .thenReturn(testResponse);

        mockMvc.perform(post("/api/v1/escalations")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.complaintId").value(1L))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(escalationService, times(1))
                .createEscalation(any(EscalationRequest.class), anyLong());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should get escalation by ID successfully")
    void testGetEscalationById_Success() throws Exception {
        when(escalationService.getEscalationById(1L))
                .thenReturn(testResponse);

        mockMvc.perform(get("/api/v1/escalations/1")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(escalationService, times(1)).getEscalationById(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should acknowledge escalation successfully")
    void testAcknowledgeEscalation_Success() throws Exception {
        testResponse.setStatus(EscalationStatus.ACKNOWLEDGED);

        when(escalationService.acknowledgeEscalation(eq(1L), anyLong()))
                .thenReturn(testResponse);

        mockMvc.perform(post("/api/v1/escalations/1/acknowledge")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACKNOWLEDGED"));

        verify(escalationService, times(1))
                .acknowledgeEscalation(eq(1L), anyLong());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should resolve escalation successfully")
    void testResolveEscalation_Success() throws Exception {
        ResolveEscalationRequest request = ResolveEscalationRequest.builder()
                .resolutionNotes("Issue resolved after investigation")
                .build();

        testResponse.setStatus(EscalationStatus.RESOLVED);

        when(escalationService.resolveEscalation(eq(1L), any(ResolveEscalationRequest.class), anyLong()))
                .thenReturn(testResponse);

        mockMvc.perform(put("/api/v1/escalations/1/resolve")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));

        verify(escalationService, times(1))
                .resolveEscalation(eq(1L), any(ResolveEscalationRequest.class), anyLong());
    }

    @Test
    void testCreateEscalation_Unauthorized() throws Exception {
        mockMvc.perform(post("/api/v1/escalations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "CITIZEN")
    @DisplayName("Should forbid CITIZEN from closing escalation")
    void testCloseEscalation_Forbidden() throws Exception {
        mockMvc.perform(post("/api/v1/escalations/1/close")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "CITIZEN")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void testHealth() throws Exception {
        mockMvc.perform(get("/api/v1/escalations/health")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Escalation Service is running"));
    }
}