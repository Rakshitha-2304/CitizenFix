package com.citizenfix.status_service.service;

import com.citizenfix.status_service.client.ComplaintServiceClient;
import com.citizenfix.status_service.dto.StatusResponse;
import com.citizenfix.status_service.dto.StatusUpdateRequest;
import com.citizenfix.status_service.enums.StatusChangeReason;
import com.citizenfix.status_service.exception.InvalidStatusException;
import com.citizenfix.status_service.exception.StatusNotFoundException;
import com.citizenfix.status_service.mapper.StatusMapper;
import com.citizenfix.status_service.model.ComplaintStatus;
import com.citizenfix.status_service.model.ComplaintStatusHistory;
import com.citizenfix.status_service.repository.ComplaintStatusHistoryRepository;
import com.citizenfix.status_service.repository.ComplaintStatusRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StatusServiceTest {

    @Mock
    private ComplaintStatusRepository complaintStatusRepository;

    @Mock
    private ComplaintStatusHistoryRepository complaintStatusHistoryRepository;

    @Mock
    private StatusMapper statusMapper;

    @Mock
    private ComplaintServiceClient complaintServiceClient;

    @InjectMocks
    private StatusService statusService;

    private ComplaintStatus testStatus;
    private StatusResponse testResponse;

    @BeforeEach
    void setUp() {
        testStatus = ComplaintStatus.builder()
                .id(1L)
                .complaintId(1L)
                .currentStatus("OPEN")
                .category("ROADS")
                .priority("HIGH")
                .citizenId(1L)
                .assignedOfficialId(null)
                .statusUpdatedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();

        testResponse = StatusResponse.builder()
                .id(1L)
                .complaintId(1L)
                .currentStatus("OPEN")
                .category("ROADS")
                .priority("HIGH")
                .citizenId(1L)
                .build();
    }

    @Test
    void testCreateOrUpdateStatus_CreateNew() {
        when(complaintStatusRepository.findByComplaintId(1L)).thenReturn(Optional.empty());
        when(complaintStatusRepository.save(any(ComplaintStatus.class))).thenReturn(testStatus);
        when(statusMapper.statusToResponse(testStatus)).thenReturn(testResponse);

        StatusResponse response = statusService.createOrUpdateStatus(
                1L, "OPEN", "ROADS", "HIGH", 1L, null);

        assertNotNull(response);
        assertEquals("OPEN", response.getCurrentStatus());
        verify(complaintStatusRepository, times(1)).save(any(ComplaintStatus.class));
    }

    @Test
    void testGetStatusByComplaintId_Success() {
        when(complaintStatusRepository.findByComplaintId(1L))
                .thenReturn(Optional.of(testStatus));
        when(statusMapper.statusToResponse(testStatus)).thenReturn(testResponse);

        StatusResponse response = statusService.getStatusByComplaintId(1L);

        assertNotNull(response);
        assertEquals(1L, response.getComplaintId());
        verify(complaintStatusRepository, times(1)).findByComplaintId(1L);
    }

    @Test
    void testGetStatusByComplaintId_NotFound() {
        when(complaintStatusRepository.findByComplaintId(999L))
                .thenReturn(Optional.empty());

        assertThrows(StatusNotFoundException.class, () -> {
            statusService.getStatusByComplaintId(999L);
        });
    }

    @Test
    void testUpdateStatus_ValidTransition() {
        ComplaintStatus existingStatus = ComplaintStatus.builder()
                .id(1L)
                .complaintId(1L)
                .currentStatus("OPEN")
                .category("ROADS")
                .priority("HIGH")
                .citizenId(1L)
                .statusUpdatedAt(LocalDateTime.now())
                .build();

        StatusUpdateRequest request = StatusUpdateRequest.builder()
                .newStatus("ASSIGNED")
                .reason(StatusChangeReason.AUTO_ASSIGNED)
                .remarks("Auto-assigned")
                .build();

        when(complaintStatusRepository.findByComplaintId(1L))
                .thenReturn(Optional.of(existingStatus));
        when(complaintStatusRepository.save(any(ComplaintStatus.class)))
                .thenReturn(existingStatus);
        when(statusMapper.statusToResponse(existingStatus))
                .thenReturn(testResponse);

        StatusResponse response = statusService.updateStatus(
                1L, request, 1L, "admin");

        assertNotNull(response);
        verify(complaintStatusRepository, times(1)).save(any(ComplaintStatus.class));
        verify(complaintStatusHistoryRepository, times(1)).save(any(ComplaintStatusHistory.class));
    }

    @Test
    void testUpdateStatus_InvalidTransition() {
        ComplaintStatus existingStatus = ComplaintStatus.builder()
                .id(1L)
                .complaintId(1L)
                .currentStatus("RESOLVED")
                .category("ROADS")
                .priority("HIGH")
                .citizenId(1L)
                .build();

        StatusUpdateRequest request = StatusUpdateRequest.builder()
                .newStatus("OPEN")
                .reason(StatusChangeReason.OTHER)
                .remarks("Invalid transition")
                .build();

        when(complaintStatusRepository.findByComplaintId(1L))
                .thenReturn(Optional.of(existingStatus));

        assertThrows(InvalidStatusException.class, () -> {
            statusService.updateStatus(1L, request, 1L, "admin");
        });
    }

    @Test
    void testUpdateStatus_InvalidStatus() {
        StatusUpdateRequest request = StatusUpdateRequest.builder()
                .newStatus("INVALID_STATUS")
                .reason(StatusChangeReason.OTHER)
                .build();

        assertThrows(InvalidStatusException.class, () -> {
            statusService.updateStatus(1L, request, 1L, "admin");
        });
    }

    @Test
    void testGetStatusById_Success() {
        when(complaintStatusRepository.findById(1L))
                .thenReturn(Optional.of(testStatus));
        when(statusMapper.statusToResponse(testStatus))
                .thenReturn(testResponse);

        StatusResponse response = statusService.getStatusById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(complaintStatusRepository, times(1)).findById(1L);
    }

    @Test
    void testGetStatusById_NotFound() {
        when(complaintStatusRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(StatusNotFoundException.class, () -> {
            statusService.getStatusById(999L);
        });
    }

    @Test
    void testGetStatusById_InvalidId() {
        assertThrows(InvalidStatusException.class, () -> {
            statusService.getStatusById(-1L);
        });

        assertThrows(InvalidStatusException.class, () -> {
            statusService.getStatusById(0L);
        });
    }
}
