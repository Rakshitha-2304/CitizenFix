package com.citizenfix.escalation_service.service;
import com.citizenfix.escalation_service.client.AssignmentServiceClient;
import com.citizenfix.escalation_service.client.ComplaintServiceClient;
import com.citizenfix.escalation_service.dto.EscalationRequest;
import com.citizenfix.escalation_service.dto.EscalationResponse;
import com.citizenfix.escalation_service.dto.ResolveEscalationRequest;
import com.citizenfix.escalation_service.enums.EscalationLevel;
import com.citizenfix.escalation_service.enums.EscalationReason;
import com.citizenfix.escalation_service.enums.EscalationStatus;
import com.citizenfix.escalation_service.exception.EscalationNotFoundException;
import com.citizenfix.escalation_service.exception.InvalidEscalationException;
import com.citizenfix.escalation_service.mapper.EscalationMapper;
import com.citizenfix.escalation_service.model.Escalation;
import com.citizenfix.escalation_service.model.EscalationHistory;
import com.citizenfix.escalation_service.repository.EscalationHistoryRepository;
import com.citizenfix.escalation_service.repository.EscalationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
@DisplayName("Escalation Service Tests")
public class EscalationServiceTest {

    @Mock
    private EscalationRepository escalationRepository;

    @Mock
    private EscalationHistoryRepository escalationHistoryRepository;

    @Mock
    private EscalationMapper escalationMapper;

    @Mock
    private ComplaintServiceClient complaintServiceClient;

    @Mock
    private AssignmentServiceClient assignmentServiceClient;

    @InjectMocks
    private EscalationService escalationService;

    private Escalation testEscalation;
    private EscalationResponse testResponse;
    private EscalationRequest testRequest;

    @BeforeEach
    void setUp() {
        testEscalation = Escalation.builder()
                .id(1L)
                .complaintId(1L)
                .escalationLevel(EscalationLevel.LEVEL_1)
                .reason(EscalationReason.STUCK_COMPLAINT)
                .status(EscalationStatus.PENDING)
                .escalatedBy(1L)
                .description("Complaint stuck for 24 hours")
                .escalatedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();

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
    @DisplayName("Should create escalation successfully")
    void testCreateEscalation_Success() {
        when(complaintServiceClient.getComplaintById(1L))
                .thenReturn(org.springframework.http.ResponseEntity.ok(new com.citizenfix.escalation_service.dto.ComplaintDTO()));
        when(escalationRepository.existsByComplaintId(1L)).thenReturn(false);
        when(escalationRepository.save(any(Escalation.class))).thenReturn(testEscalation);
        when(escalationMapper.escalationToResponse(testEscalation)).thenReturn(testResponse);

        EscalationResponse response = escalationService.createEscalation(testRequest, 1L);

        assertNotNull(response);
        assertEquals(1L, response.getComplaintId());
        assertEquals(EscalationStatus.PENDING, response.getStatus());
        verify(escalationRepository, times(1)).save(any(Escalation.class));
    }

    @Test
    @DisplayName("Should throw error when escalation already exists")
    void testCreateEscalation_AlreadyEscalated() {
        when(complaintServiceClient.getComplaintById(1L))
                .thenReturn(org.springframework.http.ResponseEntity.ok(new com.citizenfix.escalation_service.dto.ComplaintDTO()));
        when(escalationRepository.existsByComplaintId(1L)).thenReturn(true);

        assertThrows(InvalidEscalationException.class, () -> {
            escalationService.createEscalation(testRequest, 1L);
        });
    }

    @Test
    @DisplayName("Should get escalation by ID successfully")
    void testGetEscalationById_Success() {
        when(escalationRepository.findById(1L)).thenReturn(Optional.of(testEscalation));
        when(escalationMapper.escalationToResponse(testEscalation)).thenReturn(testResponse);

        EscalationResponse response = escalationService.getEscalationById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(escalationRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw error when escalation not found")
    void testGetEscalationById_NotFound() {
        when(escalationRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(EscalationNotFoundException.class, () -> {
            escalationService.getEscalationById(999L);
        });
    }

    @Test
    @DisplayName("Should acknowledge escalation successfully")
    void testAcknowledgeEscalation_Success() {
        when(escalationRepository.findById(1L)).thenReturn(Optional.of(testEscalation));
        when(escalationRepository.save(any(Escalation.class))).thenReturn(testEscalation);
        when(escalationMapper.escalationToResponse(any())).thenReturn(testResponse);

        EscalationResponse response = escalationService.acknowledgeEscalation(1L, 2L);

        assertNotNull(response);
        verify(escalationRepository, times(1)).save(any(Escalation.class));
        verify(escalationHistoryRepository, times(1)).save(any(EscalationHistory.class));
    }

    @Test
    @DisplayName("Should resolve escalation successfully")
    void testResolveEscalation_Success() {
        testEscalation.setStatus(EscalationStatus.INVESTIGATING);

        ResolveEscalationRequest request = ResolveEscalationRequest.builder()
                .resolutionNotes("Issue resolved after investigation")
                .build();

        when(escalationRepository.findById(1L)).thenReturn(Optional.of(testEscalation));
        when(escalationRepository.save(any(Escalation.class))).thenReturn(testEscalation);
        when(escalationMapper.escalationToResponse(any())).thenReturn(testResponse);

        EscalationResponse response = escalationService.resolveEscalation(1L, request, 2L);

        assertNotNull(response);
        verify(escalationRepository, times(1)).save(any(Escalation.class));
    }

    @Test
    @DisplayName("Should throw error for invalid ID")
    void testGetEscalationById_InvalidId() {
        assertThrows(InvalidEscalationException.class, () -> {
            escalationService.getEscalationById(-1L);
        });

        assertThrows(InvalidEscalationException.class, () -> {
            escalationService.getEscalationById(0L);
        });
    }
}
