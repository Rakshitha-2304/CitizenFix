package com.citizenfix.escalation_service.service;

import com.citizenfix.escalation_service.client.AssignmentServiceClient;
import com.citizenfix.escalation_service.client.ComplaintServiceClient;
import com.citizenfix.escalation_service.dto.EscalationHistoryResponse;
import com.citizenfix.escalation_service.dto.EscalationListResponse;
import com.citizenfix.escalation_service.dto.EscalationRequest;
import com.citizenfix.escalation_service.dto.EscalationResponse;
import com.citizenfix.escalation_service.dto.ResolveEscalationRequest;
import com.citizenfix.escalation_service.enums.EscalationLevel;
import com.citizenfix.escalation_service.enums.EscalationStatus;
import com.citizenfix.escalation_service.exception.EscalationNotFoundException;
import com.citizenfix.escalation_service.exception.InvalidEscalationException;
import com.citizenfix.escalation_service.mapper.EscalationMapper;
import com.citizenfix.escalation_service.model.Escalation;
import com.citizenfix.escalation_service.model.EscalationHistory;
import com.citizenfix.escalation_service.repository.EscalationHistoryRepository;
import com.citizenfix.escalation_service.repository.EscalationRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class EscalationService {

    private final EscalationRepository escalationRepository;
    private final EscalationHistoryRepository escalationHistoryRepository;
    private final EscalationMapper escalationMapper;
    private final ComplaintServiceClient complaintServiceClient;
    private final AssignmentServiceClient assignmentServiceClient;

    @Transactional
    public EscalationResponse createEscalation(EscalationRequest request, Long userId) {
        log.info("Creating escalation for complaint: {}", request.getComplaintId());


        var response = complaintServiceClient.getComplaintById(request.getComplaintId());
        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            log.warn("Complaint not found: {}", request.getComplaintId());
            throw new RuntimeException("Complaint not found");
        }


        if (escalationRepository.existsByComplaintId(request.getComplaintId())) {
            log.warn("Complaint already escalated: {}", request.getComplaintId());
            throw InvalidEscalationException.alreadyEscalated(request.getComplaintId());
        }

        Escalation escalation = Escalation.builder()
                .complaintId(request.getComplaintId())
                .escalationLevel(request.getEscalationLevel())
                .reason(request.getReason())
                .description(request.getDescription())
                .escalatedBy(userId)
                .build();

        Escalation savedEscalation = escalationRepository.save(escalation);
        log.info("Escalation created successfully for complaint: {}", request.getComplaintId());

        // Record history
        recordHistory(savedEscalation.getId(), savedEscalation.getComplaintId(),
                "Escalation Created", EscalationStatus.PENDING, EscalationStatus.PENDING,
                "Escalation initiated", userId);

        return escalationMapper.escalationToResponse(savedEscalation);
    }


    @Transactional
    public EscalationResponse getEscalationById(Long id) {
        log.info("Fetching escalation with ID: {}", id);

        if (id == null || id <= 0) {
            throw new InvalidEscalationException("Invalid escalation ID: " + id);
        }

        Escalation escalation = escalationRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Escalation not found: {}", id);
                    return EscalationNotFoundException.withId(id);
                });

        return escalationMapper.escalationToResponse(escalation);
    }

    @Transactional
    public EscalationResponse getEscalationByComplaintId(Long complaintId) {
        log.info("Fetching escalation for complaint: {}", complaintId);

        Escalation escalation = escalationRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> {
                    log.warn("Escalation not found for complaint: {}", complaintId);
                    return EscalationNotFoundException.forComplaint(complaintId);
                });

        return escalationMapper.escalationToResponse(escalation);
    }


    @Transactional
    public EscalationResponse acknowledgeEscalation(Long id, Long userId) {
        log.info("Acknowledging escalation: {}", id);

        Escalation escalation = escalationRepository.findById(id)
                .orElseThrow(() -> EscalationNotFoundException.withId(id));

        if (!escalation.getStatus().equals(EscalationStatus.PENDING)) {
            throw new InvalidEscalationException(
                    "Can only acknowledge pending escalations"
            );
        }

        escalation.setStatus(EscalationStatus.ACKNOWLEDGED);
        escalation.setAcknowledgedAt(LocalDateTime.now());
        escalation.setAssignedToUser(userId);

        Escalation updatedEscalation = escalationRepository.save(escalation);
        log.info("Escalation acknowledged: {}", id);

        // Record history
        recordHistory(id, escalation.getComplaintId(),
                "Escalation Acknowledged", EscalationStatus.PENDING, EscalationStatus.ACKNOWLEDGED,
                "Escalation acknowledged by authority", userId);

        return escalationMapper.escalationToResponse(updatedEscalation);
    }

    @Transactional
    public EscalationResponse investigateEscalation(Long id, Long userId) {
        log.info("Starting investigation for escalation: {}", id);

        Escalation escalation = escalationRepository.findById(id)
                .orElseThrow(() -> EscalationNotFoundException.withId(id));

        if (!escalation.getStatus().equals(EscalationStatus.ACKNOWLEDGED)) {
            throw new InvalidEscalationException(
                    "Can only investigate acknowledged escalations"
            );
        }

        escalation.setStatus(EscalationStatus.INVESTIGATING);

        Escalation updatedEscalation = escalationRepository.save(escalation);
        log.info("Escalation investigation started: {}", id);

        // Record history
        recordHistory(id, escalation.getComplaintId(),
                "Investigation Started", EscalationStatus.ACKNOWLEDGED, EscalationStatus.INVESTIGATING,
                "Investigation initiated", userId);

        return escalationMapper.escalationToResponse(updatedEscalation);
    }

    @Transactional
    public EscalationResponse resolveEscalation(Long id, ResolveEscalationRequest request,
                                                Long userId) {
        log.info("Resolving escalation: {}", id);

        Escalation escalation = escalationRepository.findById(id)
                .orElseThrow(() -> EscalationNotFoundException.withId(id));

        if (!escalation.getStatus().equals(EscalationStatus.INVESTIGATING)) {
            throw new InvalidEscalationException(
                    "Can only resolve escalations under investigation"
            );
        }

        escalation.setStatus(EscalationStatus.RESOLVED);
        escalation.setResolvedAt(LocalDateTime.now());
        escalation.setResolutionNotes(request.getResolutionNotes());

        Escalation updatedEscalation = escalationRepository.save(escalation);
        log.info("Escalation resolved: {}", id);

        // Record history
        recordHistory(id, escalation.getComplaintId(),
                "Escalation Resolved", EscalationStatus.INVESTIGATING, EscalationStatus.RESOLVED,
                request.getResolutionNotes(), userId);

        return escalationMapper.escalationToResponse(updatedEscalation);
    }

    @Transactional
    public EscalationResponse closeEscalation(Long id, Long userId) {
        log.info("Closing escalation: {}", id);

        Escalation escalation = escalationRepository.findById(id)
                .orElseThrow(() -> EscalationNotFoundException.withId(id));

        if (!escalation.getStatus().equals(EscalationStatus.RESOLVED)) {
            throw new InvalidEscalationException(
                    "Can only close resolved escalations"
            );
        }

        escalation.setStatus(EscalationStatus.CLOSED);

        Escalation updatedEscalation = escalationRepository.save(escalation);
        log.info("Escalation closed: {}", id);

        // Record history
        recordHistory(id, escalation.getComplaintId(),
                "Escalation Closed", EscalationStatus.RESOLVED, EscalationStatus.CLOSED,
                "Escalation closed", userId);

        return escalationMapper.escalationToResponse(updatedEscalation);
    }

    @Transactional
    public EscalationListResponse getEscalationsByStatus(EscalationStatus status,
                                                         int page, int size) {
        log.info("Fetching escalations with status: {}", status);

        validatePaginationParams(page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("escalatedAt").descending());
        Page<Escalation> escalations = escalationRepository.findByStatus(status, pageable);

        Page<EscalationResponse> responses = escalations.map(escalationMapper::escalationToResponse);
        return EscalationListResponse.fromPage(responses);
    }

    @Transactional
    public EscalationListResponse getEscalationsByLevel(EscalationLevel level,
                                                        int page, int size) {
        log.info("Fetching escalations with level: {}", level);

        validatePaginationParams(page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("escalatedAt").descending());
        Page<Escalation> escalations = escalationRepository.findByEscalationLevel(level, pageable);

        Page<EscalationResponse> responses = escalations.map(escalationMapper::escalationToResponse);
        return EscalationListResponse.fromPage(responses);
    }

    @Transactional
    public EscalationListResponse getEscalationsAssignedToUser(Long userId, int page, int size) {
        log.info("Fetching escalations assigned to user: {}", userId);

        validatePaginationParams(page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("escalatedAt").descending());
        Page<Escalation> escalations = escalationRepository
                .findByAssignedToUser(userId, pageable);

        Page<EscalationResponse> responses = escalations.map(escalationMapper::escalationToResponse);
        return EscalationListResponse.fromPage(responses);
    }

    @Transactional
    public EscalationListResponse getAllEscalations(int page, int size) {
        log.info("Fetching all escalations");

        validatePaginationParams(page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("escalatedAt").descending());
        Page<Escalation> escalations = escalationRepository.findAll(pageable);

        Page<EscalationResponse> responses = escalations.map(escalationMapper::escalationToResponse);
        return EscalationListResponse.fromPage(responses);
    }

    @Transactional
    public EscalationListResponse getEscalationHistory(Long escalationId, int page, int size) {
        log.info("Fetching history for escalation: {}", escalationId);

        // Verify escalation exists
        escalationRepository.findById(escalationId)
                .orElseThrow(() -> EscalationNotFoundException.withId(escalationId));

        validatePaginationParams(page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("changedAt").descending());
        Page<EscalationHistory> history = escalationHistoryRepository
                .findByEscalationId(escalationId, pageable);

        // Convert to response (you might want to create separate response for history)
        Page<EscalationHistoryResponse> responses =
                history.map(escalationMapper::historyToResponse);

        // Return as EscalationListResponse (ideally you'd have separate response)
        return EscalationListResponse.builder()
                .currentPage(responses.getNumber())
                .totalPages(responses.getTotalPages())
                .totalElements(responses.getTotalElements())
                .pageSize(responses.getSize())
                .build();
    }

    private void recordHistory(Long escalationId, Long complaintId, String action,
                               EscalationStatus oldStatus, EscalationStatus newStatus,
                               String remarks, Long changedBy) {
        EscalationHistory history = EscalationHistory.builder()
                .escalationId(escalationId)
                .complaintId(complaintId)
                .action(action)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .remarks(remarks)
                .changedBy(changedBy)
                .build();

        escalationHistoryRepository.save(history);
        log.debug("Escalation history recorded: {} - {} to {}", escalationId, oldStatus, newStatus);
    }

    private void validatePaginationParams(int page, int size) {
        if (page < 0) {
            throw new InvalidEscalationException("Page number cannot be negative");
        }

        if (size <= 0 || size > 100) {
            throw new InvalidEscalationException("Page size must be between 1 and 100");
        }
    }
}
