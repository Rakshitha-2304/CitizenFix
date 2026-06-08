package com.citizenfix.assignment_service.controller;

import com.citizenfix.assignment_service.config.UserPrincipal;
import com.citizenfix.assignment_service.dto.AssignmentFilterRequest;
import com.citizenfix.assignment_service.dto.AssignmentListResponse;
import com.citizenfix.assignment_service.dto.AssignmentResponse;
import com.citizenfix.assignment_service.dto.ReassignRequest;
import com.citizenfix.assignment_service.service.AssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/assignments")
@Slf4j
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    private Long getUserIdFromAuth(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            return ((UserPrincipal) authentication.getPrincipal()).getId();
        }
        log.warn("Could not extract user ID from authentication principal");
        return null;
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OFFICIAL')")
    public ResponseEntity<AssignmentResponse> getAssignmentById(@PathVariable Long id) {
        log.info("Get assignment request for assignment ID: {}", id);
        AssignmentResponse response = assignmentService.getAssignmentById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/complaint/{complaintId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AssignmentResponse> getAssignmentByComplaintId(@PathVariable Long complaintId) {
        log.info("Get assignment request for complaint ID: {}", complaintId);
        AssignmentResponse response = assignmentService.getAssignmentByComplaintId(complaintId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-assignments")
    @PreAuthorize("hasRole('OFFICIAL')")
    public ResponseEntity<AssignmentListResponse> getMyAssignments(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long officialId = getUserIdFromAuth(authentication);
        log.info("Get my assignments request from official: {}", officialId);
        AssignmentListResponse response = assignmentService.getMyAssignments(officialId, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-pending")
    @PreAuthorize("hasRole('OFFICIAL')")
    public ResponseEntity<AssignmentListResponse> getMyPendingAssignments(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long officialId = getUserIdFromAuth(authentication);
        log.info("Get my pending assignments request from official: {}", officialId);
        AssignmentListResponse response = assignmentService.getMyPendingAssignments(officialId, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AssignmentListResponse> getAllAssignments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Get all assignments request");
        AssignmentListResponse response = assignmentService.getAllAssignments(page, size);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/accept")
    @PreAuthorize("hasRole('OFFICIAL')")
    public ResponseEntity<AssignmentResponse> acceptAssignment(
            @PathVariable Long id,
            Authentication authentication) {

        Long officialId = getUserIdFromAuth(authentication);
        log.info("Accept assignment request from official: {} for assignment: {}", officialId, id);
        AssignmentResponse response = assignmentService.acceptAssignment(id, officialId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('OFFICIAL')")
    public ResponseEntity<AssignmentResponse> rejectAssignment(
            @PathVariable Long id,
            @RequestParam String reason,
            Authentication authentication) {

        Long officialId = getUserIdFromAuth(authentication);
        log.info("Reject assignment request from official: {} for assignment: {}", officialId, id);
        AssignmentResponse response = assignmentService.rejectAssignment(id, officialId, reason);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/reassign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AssignmentResponse> reassignAssignment(
            @PathVariable Long id,
            @Valid @RequestBody ReassignRequest request,
            Authentication authentication) {

        Long adminId = getUserIdFromAuth(authentication);
        log.info("Reassign assignment request from admin: {} for assignment: {}", adminId, id);
        AssignmentResponse response = assignmentService.reassignAssignment(id, request, adminId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasRole('OFFICIAL')")
    public ResponseEntity<AssignmentResponse> markCompleted(
            @PathVariable Long id,
            Authentication authentication) {

        Long officialId = getUserIdFromAuth(authentication);
        log.info("Mark completed request from official: {} for assignment: {}", officialId, id);
        AssignmentResponse response = assignmentService.markCompleted(id, officialId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/filter")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AssignmentListResponse> filterAssignments(
            @Valid @RequestBody AssignmentFilterRequest filter) {

        log.info("Filter assignments request with filters: {}", filter);
        AssignmentListResponse response = assignmentService.filterAssignments(filter);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        log.info("Health check request");
        return ResponseEntity.ok("Assignment Service is running");
    }
}