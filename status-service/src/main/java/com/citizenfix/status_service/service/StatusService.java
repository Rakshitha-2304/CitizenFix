package com.citizenfix.status_service.service;

import com.citizenfix.status_service.client.ComplaintServiceClient;
import com.citizenfix.status_service.dto.*;
import com.citizenfix.status_service.enums.StatusChangeReason;
import com.citizenfix.status_service.exception.InvalidStatusException;
import com.citizenfix.status_service.exception.StatusNotFoundException;
import com.citizenfix.status_service.mapper.StatusMapper;
import com.citizenfix.status_service.model.ComplaintStatus;
import com.citizenfix.status_service.model.ComplaintStatusHistory;
import com.citizenfix.status_service.repository.ComplaintStatusHistoryRepository;
import com.citizenfix.status_service.repository.ComplaintStatusRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class StatusService {

    private final ComplaintStatusRepository complaintStatusRepository;
    private final ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
    private final StatusMapper statusMapper;
    private final ComplaintServiceClient complaintServiceClient;

    private static final List<String> VALID_STATUSES = Arrays.asList(
            "OPEN", "ASSIGNED", "IN_PROGRESS", "RESOLVED", "CLOSED"
    );


    @Transactional
    public StatusResponse createOrUpdateStatus(Long complaintId, String status, String category,
                                               String priority, Long citizenId, Long officialId) {
        log.info("Creating/Updating status for complaint: {}", complaintId);

        validateStatus(status);

        ComplaintStatus complaintStatus = complaintStatusRepository.findByComplaintId(complaintId)
                .orElseGet(() -> {
                    log.info("Creating new status record for complaint: {}", complaintId);
                    return ComplaintStatus.builder()
                            .complaintId(complaintId)
                            .category(category)
                            .priority(priority)
                            .citizenId(citizenId)
                            .build();
                });

        complaintStatus.setCurrentStatus(status);
        complaintStatus.setAssignedOfficialId(officialId);
        complaintStatus.setStatusUpdatedAt(LocalDateTime.now());

        ComplaintStatus savedStatus = complaintStatusRepository.save(complaintStatus);
        log.info("Status created/updated successfully for complaint: {}", complaintId);

        return statusMapper.statusToResponse(savedStatus);
    }

    @Transactional
    public StatusResponse updateStatus(Long complaintId, StatusUpdateRequest request,
                                       Long userId, String userName) {
        log.info("Updating status for complaint: {} to: {}", complaintId, request.getNewStatus());

        validateStatus(request.getNewStatus());

        ComplaintStatus complaintStatus = complaintStatusRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> {
                    log.warn("Status not found for complaint: {}", complaintId);
                    return StatusNotFoundException.forComplaint(complaintId);
                });

        validateStatusTransition(complaintStatus.getCurrentStatus(), request.getNewStatus());

        String oldStatus = complaintStatus.getCurrentStatus();
        complaintStatus.setCurrentStatus(request.getNewStatus());
        complaintStatus.setStatusUpdatedAt(LocalDateTime.now());
        complaintStatus.setLastUpdatedBy(userName);

        ComplaintStatus updatedStatus = complaintStatusRepository.save(complaintStatus);
        log.info("Status updated successfully for complaint: {}", complaintId);

        recordStatusHistory(complaintId, oldStatus, request.getNewStatus(),
                request.getReason(), userName, userId, request.getRemarks());

        try {
            UpdateStatusDTO statusDTO = UpdateStatusDTO.builder()
                    .status(request.getNewStatus())
                    .remarks(request.getRemarks())
                    .build();
            complaintServiceClient.updateComplaintStatus(complaintId, statusDTO);
            log.info("Complaint Service updated with new status");
        } catch (Exception ex) {
            log.warn("Failed to update Complaint Service: {}", ex.getMessage());
        }

        return statusMapper.statusToResponse(updatedStatus);
    }

    @Transactional
    public StatusResponse getStatusByComplaintId(Long complaintId) {
        log.info("Fetching status for complaint: {}", complaintId);

        ComplaintStatus status = complaintStatusRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> {
                    log.warn("Status not found for complaint: {}", complaintId);
                    return StatusNotFoundException.forComplaint(complaintId);
                });

        return statusMapper.statusToResponse(status);
    }

    @Transactional
    public StatusResponse getStatusById(Long id) {
        log.info("Fetching status with ID: {}", id);

        if (id == null || id <= 0) {
            throw new InvalidStatusException("Invalid status ID: " + id);
        }

        ComplaintStatus status = complaintStatusRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Status not found: {}", id);
                    return StatusNotFoundException.withId(id);
                });

        return statusMapper.statusToResponse(status);
    }

    @Transactional
    public StatusTimelineResponse getStatusTimeline(Long complaintId) {
        log.info("Fetching status timeline for complaint: {}", complaintId);

        ComplaintStatus status = complaintStatusRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> StatusNotFoundException.forComplaint(complaintId));

        Pageable pageable = PageRequest.of(0, Integer.MAX_VALUE,
                Sort.by("changedAt").ascending());
        Page<ComplaintStatusHistory> historyPage =
                complaintStatusHistoryRepository.findByComplaintId(complaintId, pageable);

        return StatusTimelineResponse.builder()
                .complaintId(complaintId)
                .currentStatus(status.getCurrentStatus())
                .createdAt(status.getCreatedAt())
                .lastUpdatedAt(status.getStatusUpdatedAt())
                .totalStatusChanges((int) historyPage.getTotalElements())
                .timeline(historyPage.getContent().stream()
                        .map(statusMapper::historyToResponse)
                        .toList())
                .build();
    }

    @Transactional
    public StatusListResponse getMyStatuses(Long citizenId, int page, int size) {
        log.info("Fetching statuses for citizen: {}", citizenId);

        validatePaginationParams(page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("statusUpdatedAt").descending());
        Page<ComplaintStatus> statuses = complaintStatusRepository
                .findByCitizenId(citizenId, pageable);

        Page<StatusResponse> responses = statuses.map(statusMapper::statusToResponse);
        return StatusListResponse.fromPage(responses);
    }

    @Transactional
    public StatusListResponse getStatusesByOfficial(Long officialId, int page, int size) {
        log.info("Fetching statuses for official: {}", officialId);

        validatePaginationParams(page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("statusUpdatedAt").descending());
        Page<ComplaintStatus> statuses = complaintStatusRepository
                .findByAssignedOfficialId(officialId, pageable);

        Page<StatusResponse> responses = statuses.map(statusMapper::statusToResponse);
        return StatusListResponse.fromPage(responses);
    }

    @Transactional
    public StatusListResponse getAllStatuses(int page, int size) {
        log.info("Fetching all statuses");

        validatePaginationParams(page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("statusUpdatedAt").descending());
        Page<ComplaintStatus> statuses = complaintStatusRepository.findAll(pageable);

        Page<StatusResponse> responses = statuses.map(statusMapper::statusToResponse);
        return StatusListResponse.fromPage(responses);
    }

    @Transactional
    public StatusListResponse getStatusesByCategory(String category, int page, int size) {
        log.info("Fetching statuses for category: {}", category);

        validatePaginationParams(page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("statusUpdatedAt").descending());
        Page<ComplaintStatus> statuses = complaintStatusRepository
                .findByCategory(category, pageable);

        Page<StatusResponse> responses = statuses.map(statusMapper::statusToResponse);
        return StatusListResponse.fromPage(responses);
    }


    @Transactional
    public StatusListResponse getStatusesByStatus(String status, int page, int size) {
        log.info("Fetching complaints with status: {}", status);

        validateStatus(status);
        validatePaginationParams(page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("statusUpdatedAt").descending());
        Page<ComplaintStatus> statuses = complaintStatusRepository
                .findByCurrentStatus(status, pageable);

        Page<StatusResponse> responses = statuses.map(statusMapper::statusToResponse);
        return StatusListResponse.fromPage(responses);
    }

    private void recordStatusHistory(Long complaintId, String oldStatus, String newStatus,
                                     StatusChangeReason reason, String changedBy,
                                     Long changedByUserId, String remarks) {
        ComplaintStatusHistory history = ComplaintStatusHistory.builder()
                .complaintId(complaintId)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .reason(reason)
                .changedBy(changedBy)
                .changedByUserId(changedByUserId)
                .remarks(remarks)
                .build();

        complaintStatusHistoryRepository.save(history);
        log.debug("Status history recorded: {} - {} to {}", complaintId, oldStatus, newStatus);
    }

    private void validateStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new InvalidStatusException("Status cannot be null or blank");
        }

        if (!VALID_STATUSES.contains(status)) {
            throw new InvalidStatusException("Invalid status: " + status +
                    ". Valid statuses are: " + VALID_STATUSES);
        }
    }

    private void validateStatusTransition(String currentStatus, String newStatus) {
        log.debug("Validating status transition from {} to {}", currentStatus, newStatus);

        if (currentStatus.equals("OPEN") &&
                (newStatus.equals("ASSIGNED") || newStatus.equals("CLOSED"))) {
            return;
        }

        if (currentStatus.equals("ASSIGNED") &&
                (newStatus.equals("IN_PROGRESS") || newStatus.equals("CLOSED"))) {
            return;
        }

        if (currentStatus.equals("IN_PROGRESS") &&
                (newStatus.equals("RESOLVED") || newStatus.equals("CLOSED"))) {
            return;
        }

        if (currentStatus.equals("RESOLVED")) {
            if (newStatus.equals("CLOSED")) {
                return;
            }
            log.warn("Cannot transition from RESOLVED status");
            throw InvalidStatusException.invalidTransition(currentStatus, newStatus);
        }

        log.warn("Invalid status transition from {} to {}", currentStatus, newStatus);
        throw InvalidStatusException.invalidTransition(currentStatus, newStatus);
    }

    private void validatePaginationParams(int page, int size) {
        if (page < 0) {
            throw new InvalidStatusException("Page number cannot be negative");
        }

        if (size <= 0 || size > 100) {
            throw new InvalidStatusException("Page size must be between 1 and 100");
        }
    }
}
