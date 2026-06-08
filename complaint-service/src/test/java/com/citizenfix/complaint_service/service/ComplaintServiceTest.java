package com.citizenfix.complaint_service.service;

import com.citizenfix.complaint_service.dto.UpdateStatusRequest;
import com.citizenfix.complaint_service.enums.ComplaintStatus;
import com.citizenfix.complaint_service.exception.InvalidComplaintException;
import com.citizenfix.complaint_service.mapper.ComplaintMapper;
import com.citizenfix.complaint_service.model.Complaint;
import com.citizenfix.complaint_service.repository.ComplaintRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComplaintServiceTest {

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private ComplaintMapper complaintMapper;

    @Mock
    private KafkaProducerService kafkaProducerService;

    @InjectMocks
    private ComplaintService complaintService;

    private Complaint complaint;

    @BeforeEach
    void setUp() {
        complaint = Complaint.builder()
                .id(1L)
                .status(ComplaintStatus.OPEN)
                .assignedOfficialId(100L)
                .build();
    }

    @Test
    void updateComplaintStatus_Success_AsAssignedOfficial() {
        UpdateStatusRequest request = UpdateStatusRequest.builder()
                .status(ComplaintStatus.IN_PROGRESS)
                .build();

        when(complaintRepository.findById(1L)).thenReturn(Optional.of(complaint));
        when(complaintRepository.save(any(Complaint.class))).thenReturn(complaint);

        assertDoesNotThrow(() -> complaintService.updateComplaintStatus(1L, request, 100L, "OFFICIAL"));
        assertEquals(ComplaintStatus.IN_PROGRESS, complaint.getStatus());
        verify(complaintRepository).save(complaint);
    }

    @Test
    void updateComplaintStatus_Success_AsAdmin_BypassAssignment() {
        UpdateStatusRequest request = UpdateStatusRequest.builder()
                .status(ComplaintStatus.IN_PROGRESS)
                .build();

        // Assigned to official 100, but update by user 999 (ADMIN)
        when(complaintRepository.findById(1L)).thenReturn(Optional.of(complaint));
        when(complaintRepository.save(any(Complaint.class))).thenReturn(complaint);

        assertDoesNotThrow(() -> complaintService.updateComplaintStatus(1L, request, 999L, "ADMIN"));
        assertEquals(ComplaintStatus.IN_PROGRESS, complaint.getStatus());
    }

    @Test
    void updateComplaintStatus_Fail_NotAssignedOfficial() {
        UpdateStatusRequest request = UpdateStatusRequest.builder()
                .status(ComplaintStatus.IN_PROGRESS)
                .build();

        when(complaintRepository.findById(1L)).thenReturn(Optional.of(complaint));

        assertThrows(InvalidComplaintException.class, () -> 
            complaintService.updateComplaintStatus(1L, request, 200L, "OFFICIAL")
        );
    }

    @Test
    void validateStatusTransition_ValidTransitions() {
        // OPEN -> ASSIGNED
        testTransition(ComplaintStatus.OPEN, ComplaintStatus.ASSIGNED, true);
        // OPEN -> IN_PROGRESS
        testTransition(ComplaintStatus.OPEN, ComplaintStatus.IN_PROGRESS, true);
        // ASSIGNED -> IN_PROGRESS
        testTransition(ComplaintStatus.ASSIGNED, ComplaintStatus.IN_PROGRESS, true);
        // IN_PROGRESS -> RESOLVED
        testTransition(ComplaintStatus.IN_PROGRESS, ComplaintStatus.RESOLVED, true);
        // RESOLVED -> CLOSED
        testTransition(ComplaintStatus.RESOLVED, ComplaintStatus.CLOSED, true);
    }

    @Test
    void validateStatusTransition_InvalidTransitions() {
        // CLOSED -> OPEN
        testTransition(ComplaintStatus.CLOSED, ComplaintStatus.OPEN, false);
        // RESOLVED -> IN_PROGRESS
        testTransition(ComplaintStatus.RESOLVED, ComplaintStatus.IN_PROGRESS, false);
    }

    private void testTransition(ComplaintStatus from, ComplaintStatus to, boolean expectedValid) {
        complaint.setStatus(from);
        UpdateStatusRequest request = UpdateStatusRequest.builder().status(to).build();
        
        lenient().when(complaintRepository.findById(1L)).thenReturn(Optional.of(complaint));
        lenient().when(complaintRepository.save(any(Complaint.class))).thenReturn(complaint);

        if (expectedValid) {
            assertDoesNotThrow(() -> complaintService.updateComplaintStatus(1L, request, 100L, "OFFICIAL"));
        } else {
            assertThrows(InvalidComplaintException.class, () -> 
                complaintService.updateComplaintStatus(1L, request, 100L, "OFFICIAL")
            );
        }
    }
}
