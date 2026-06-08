package com.citizenfix.assignment_service.service;

import com.citizenfix.assignment_service.client.ComplaintServiceClient;
import com.citizenfix.assignment_service.dto.*;
import com.citizenfix.assignment_service.enums.AssignmentStatus;
import com.citizenfix.assignment_service.event.ComplaintCreatedEvent;
import com.citizenfix.assignment_service.exception.AssignmentNotFoundException;
import com.citizenfix.assignment_service.exception.InvalidAssignmentException;
import com.citizenfix.assignment_service.mapper.AssignmentMapper;
import com.citizenfix.assignment_service.model.Assignment;
import com.citizenfix.assignment_service.model.AssignmentHistory;
import com.citizenfix.assignment_service.repository.AssignmentHistoryRepository;
import com.citizenfix.assignment_service.repository.AssignmentRepository;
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
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final AssignmentHistoryRepository assignmentHistoryRepository;
    private final AssignmentMapper assignmentMapper;
    private final OfficialAllocationService officialAllocationService;
    private final ComplaintServiceClient complaintServiceClient;

    @Transactional
    public void autoAssignComplaint(ComplaintCreatedEvent event) {
        log.info("Auto-assigning complaint: {}", event.getComplaintId());

        try {
            if (assignmentRepository.existsByComplaintId(event.getComplaintId())) {
                log.warn("Complaint already assigned: {}", event.getComplaintId());
                throw InvalidAssignmentException.alreadyAssigned(event.getComplaintId());
            }

            Long officialId = officialAllocationService.findLeastBusyOfficial(event.getCategory());

            Assignment assignment = Assignment.builder()
                    .complaintId(event.getComplaintId())
                    .assignedOfficialId(officialId)
                    .category(event.getCategory())
                    .status(AssignmentStatus.ASSIGNED)
                    .remarks("Auto-assigned based on category: " + event.getCategory())
                    .build();

            Assignment savedAssignment = assignmentRepository.save(assignment);
            log.info("Complaint auto-assigned successfully: {} -> Official: {}",
                    event.getComplaintId(), officialId);

            try {
                complaintServiceClient.assignOfficial(event.getComplaintId(), officialId);
                log.info("Complaint Service updated with assignment");
            } catch (Exception ex) {
                log.warn("Failed to update Complaint Service: {}", ex.getMessage());
            }

            recordHistory(savedAssignment, null, officialId, "ASSIGNED", "Auto-assigned");

        } catch (Exception ex) {
            log.error("Error auto-assigning complaint {}: {}", event.getComplaintId(), ex.getMessage(), ex);
            throw new RuntimeException("Failed to auto-assign complaint", ex);
        }
    }

    @Transactional
    public AssignmentResponse getAssignmentById(Long id) {
        log.info("Fetching assignment with ID: {}", id);

        if (id == null || id <= 0) {
            throw new InvalidAssignmentException("Invalid assignment ID: " + id);
        }

        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Assignment not found: {}", id);
                    return AssignmentNotFoundException.withId(id);
                });

        return assignmentMapper.assignmentToResponse(assignment);
    }

    @Transactional
    public AssignmentResponse getAssignmentByComplaintId(Long complaintId) {
        log.info("Fetching assignment for complaint: {}", complaintId);

        Assignment assignment = assignmentRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> {
                    log.warn("No assignment found for complaint: {}", complaintId);
                    return AssignmentNotFoundException.forComplaint(complaintId);
                });

        return assignmentMapper.assignmentToResponse(assignment);
    }

    @Transactional
    public AssignmentListResponse getMyAssignments(Long officialId, int page, int size) {
        log.info("Fetching assignments for official: {}", officialId);

        validatePaginationParams(page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("assignedAt").descending());
        Page<Assignment> assignments = assignmentRepository.findByAssignedOfficialId(officialId, pageable);

        Page<AssignmentResponse> responses = assignments.map(assignmentMapper::assignmentToResponse);
        return AssignmentListResponse.fromPage(responses);
    }

    @Transactional
    public AssignmentListResponse getMyPendingAssignments(Long officialId, int page, int size) {
        log.info("Fetching pending assignments for official: {}", officialId);

        validatePaginationParams(page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("assignedAt").descending());
        Page<Assignment> assignments = assignmentRepository
                .findByAssignedOfficialIdAndStatus(officialId, AssignmentStatus.ASSIGNED, pageable);

        Page<AssignmentResponse> responses = assignments.map(assignmentMapper::assignmentToResponse);
        return AssignmentListResponse.fromPage(responses);
    }

    @Transactional
    public AssignmentListResponse getAllAssignments(int page, int size) {
        log.info("Fetching all assignments");

        validatePaginationParams(page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("assignedAt").descending());
        Page<Assignment> assignments = assignmentRepository.findAll(pageable);

        Page<AssignmentResponse> responses = assignments.map(assignmentMapper::assignmentToResponse);
        return AssignmentListResponse.fromPage(responses);
    }

    @Transactional
    public AssignmentResponse acceptAssignment(Long assignmentId, Long officialId) {
        log.info("Official {} accepting assignment: {}", officialId, assignmentId);

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> AssignmentNotFoundException.withId(assignmentId));

        if (!assignment.getAssignedOfficialId().equals(officialId)) {
            throw new InvalidAssignmentException("You are not assigned to this complaint");
        }

        if (assignment.getStatus() != AssignmentStatus.ASSIGNED) {
            throw InvalidAssignmentException.statusTransitionInvalid(
                    assignment.getStatus().toString(),
                    AssignmentStatus.ACCEPTED.toString()
            );
        }

        assignment.setStatus(AssignmentStatus.ACCEPTED);
        assignment.setAcceptedAt(LocalDateTime.now());

        Assignment updatedAssignment = assignmentRepository.save(assignment);
        log.info("Assignment accepted: {}", assignmentId);

        recordHistory(updatedAssignment, officialId, officialId, "ACCEPTED", "Assignment accepted by official");

        return assignmentMapper.assignmentToResponse(updatedAssignment);
    }

    @Transactional
    public AssignmentResponse rejectAssignment(Long assignmentId, Long officialId, String reason) {
        log.info("Official {} rejecting assignment: {}", officialId, assignmentId);

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> AssignmentNotFoundException.withId(assignmentId));

        if (!assignment.getAssignedOfficialId().equals(officialId)) {
            throw new InvalidAssignmentException("You are not assigned to this complaint");
        }

        if (assignment.getStatus() != AssignmentStatus.ASSIGNED) {
            throw InvalidAssignmentException.statusTransitionInvalid(
                    assignment.getStatus().toString(),
                    AssignmentStatus.REJECTED.toString()
            );
        }

        assignment.setStatus(AssignmentStatus.REJECTED);
        assignment.setRejectedAt(LocalDateTime.now());
        assignment.setRemarks(reason);

        Assignment updatedAssignment = assignmentRepository.save(assignment);
        log.info("Assignment rejected: {}", assignmentId);

        recordHistory(updatedAssignment, officialId, officialId, "REJECTED", reason);

        return assignmentMapper.assignmentToResponse(updatedAssignment);
    }

    @Transactional
    public AssignmentResponse reassignAssignment(Long assignmentId, ReassignRequest request, Long adminId) {
        log.info("Reassigning assignment {} to official: {}", assignmentId, request.getNewOfficialId());

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> AssignmentNotFoundException.withId(assignmentId));

        if (assignment.getAssignedOfficialId().equals(request.getNewOfficialId())) {
            throw new InvalidAssignmentException("Cannot reassign to the same official");
        }

        if (!officialAllocationService.isOfficialAvailable(request.getNewOfficialId(), assignment.getCategory())) {
            throw new InvalidAssignmentException(
                    "Official is not authorized to handle " + assignment.getCategory() + " complaints"
            );
        }

        Long previousOfficialId = assignment.getAssignedOfficialId();
        assignment.setPreviousOfficialId(previousOfficialId);
        assignment.setAssignedOfficialId(request.getNewOfficialId());
        assignment.setStatus(AssignmentStatus.REASSIGNED);
        assignment.setReassignedAt(LocalDateTime.now());
        assignment.setRemarks(request.getReason());

        Assignment updatedAssignment = assignmentRepository.save(assignment);
        log.info("Assignment reassigned: {} from {} to {}",
                assignmentId, previousOfficialId, request.getNewOfficialId());

        recordHistory(updatedAssignment, previousOfficialId, request.getNewOfficialId(), "REASSIGNED", request.getReason());

        return assignmentMapper.assignmentToResponse(updatedAssignment);
    }

    @Transactional
    public AssignmentResponse markCompleted(Long assignmentId, Long officialId) {
        log.info("Official {} marking assignment completed: {}", officialId, assignmentId);

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> AssignmentNotFoundException.withId(assignmentId));

        if (!assignment.getAssignedOfficialId().equals(officialId)) {
            throw new InvalidAssignmentException("You are not assigned to this complaint");
        }

        assignment.setStatus(AssignmentStatus.COMPLETED);
        assignment.setCompletedAt(LocalDateTime.now());

        Assignment updatedAssignment = assignmentRepository.save(assignment);
        log.info("Assignment marked completed: {}", assignmentId);

        try {
            UpdateComplaintRequest updateRequest = UpdateComplaintRequest.builder()
                    .status("RESOLVED")
                    .remarks("Completed by official")
                    .build();

            complaintServiceClient.updateComplaintStatus(assignment.getComplaintId(), updateRequest);
            log.info("Complaint Service updated with RESOLVED status");
        } catch (Exception ex) {
            log.warn("Failed to update Complaint Service: {}", ex.getMessage());
        }

        recordHistory(updatedAssignment, officialId, officialId, "COMPLETED", "Task completed by official");

        return assignmentMapper.assignmentToResponse(updatedAssignment);
    }

    @Transactional
    public AssignmentListResponse filterAssignments(AssignmentFilterRequest filter) {
        log.info("Filtering assignments with filters: {}", filter);

        validatePaginationParams(filter.getPage(), filter.getSize());

        Pageable pageable = PageRequest.of(
                filter.getPage(),
                filter.getSize(),
                Sort.by(filter.getSortBy()).descending()
        );

        Page<Assignment> assignments;

        if (filter.getOfficialId() != null && filter.getStatus() != null) {
            assignments = assignmentRepository
                    .findByAssignedOfficialIdAndStatus(filter.getOfficialId(), filter.getStatus(), pageable);
        } else if (filter.getOfficialId() != null) {
            assignments = assignmentRepository.findByAssignedOfficialId(filter.getOfficialId(), pageable);
        } else if (filter.getStatus() != null) {
            assignments = assignmentRepository.findByStatus(filter.getStatus(), pageable);
        } else if (filter.getCategory() != null) {
            assignments = assignmentRepository.findByCategory(filter.getCategory(), pageable);
        } else {
            assignments = assignmentRepository.findAll(pageable);
        }

        Page<AssignmentResponse> responses = assignments.map(assignmentMapper::assignmentToResponse);
        return AssignmentListResponse.fromPage(responses);
    }

    private void recordHistory(Assignment assignment, Long fromOfficialId, Long toOfficialId,
                               String action, String reason) {
        AssignmentHistory history = AssignmentHistory.builder()
                .assignmentId(assignment.getId())
                .complaintId(assignment.getComplaintId())
                .fromOfficialId(fromOfficialId)
                .toOfficialId(toOfficialId)
                .action(action)
                .reason(reason)
                .build();

        assignmentHistoryRepository.save(history);
        log.debug("Assignment history recorded: {} - {}", assignment.getId(), action);
    }

    private void validatePaginationParams(int page, int size) {
        if (page < 0) {
            throw new InvalidAssignmentException("Page number cannot be negative");
        }

        if (size <= 0 || size > 100) {
            throw new InvalidAssignmentException("Page size must be between 1 and 100");
        }
    }
}
