package com.citizenfix.status_service.controller;

import com.citizenfix.status_service.config.UserPrincipal;
import com.citizenfix.status_service.dto.*;
import com.citizenfix.status_service.service.StatusAnalyticsService;
import com.citizenfix.status_service.service.StatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/statuses")
@Slf4j
@RequiredArgsConstructor
public class StatusController {

    private final StatusService statusService;
    private final StatusAnalyticsService analyticsService;

    private Long getUserIdFromAuth(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            return ((UserPrincipal) authentication.getPrincipal()).getId();
        }
        return null;
    }

    private String getUserNameFromAuth(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            return ((UserPrincipal) authentication.getPrincipal()).getUsername();
        }
        return authentication != null ? authentication.getName() : "anonymous";
    }


    @GetMapping("/complaint/{complaintId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<StatusResponse> getStatusByComplaintId(@PathVariable Long complaintId) {
        log.info("Get status request for complaint ID: {}", complaintId);

        StatusResponse response = statusService.getStatusByComplaintId(complaintId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<StatusResponse> getStatusById(@PathVariable Long id) {
        log.info("Get status request for status ID: {}", id);

        StatusResponse response = statusService.getStatusById(id);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/complaint/{complaintId}/timeline")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<StatusTimelineResponse> getStatusTimeline(@PathVariable Long complaintId) {
        log.info("Get status timeline request for complaint ID: {}", complaintId);

        StatusTimelineResponse response = statusService.getStatusTimeline(complaintId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-statuses")
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<StatusListResponse> getMyStatuses(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long citizenId = getUserIdFromAuth(authentication);
        log.info("Get my statuses request from citizen: {}", citizenId);

        StatusListResponse response = statusService.getMyStatuses(citizenId, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/official/{officialId}")
    @PreAuthorize("hasRole('OFFICIAL') or hasRole('ADMIN')")
    public ResponseEntity<StatusListResponse> getStatusesByOfficial(
            @PathVariable Long officialId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Get statuses request for official: {}", officialId);

        StatusListResponse response = statusService.getStatusesByOfficial(officialId, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StatusListResponse> getAllStatuses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Get all statuses request");

        StatusListResponse response = statusService.getAllStatuses(page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/category/{category}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StatusListResponse> getStatusesByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Get statuses request for category: {}", category);

        StatusListResponse response = statusService.getStatusesByCategory(category, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/current/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StatusListResponse> getStatusesByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Get statuses request with status: {}", status);

        StatusListResponse response = statusService.getStatusesByStatus(status, page, size);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/complaint/{complaintId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OFFICIAL')")
    public ResponseEntity<StatusResponse> updateStatus(
            @PathVariable Long complaintId,
            @Valid @RequestBody StatusUpdateRequest request,
            Authentication authentication) {

        Long userId = getUserIdFromAuth(authentication);
        String userName = getUserNameFromAuth(authentication);
        log.info("Update status request from user: {} for complaint: {}", userId, complaintId);

        StatusResponse response = statusService.updateStatus(complaintId, request, userId, userName);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/analytics/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StatusStatisticsResponse> getStatistics() {
        log.info("Get statistics request");

        StatusStatisticsResponse response = analyticsService.getStatusStatistics();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/analytics/category/{category}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StatusStatisticsResponse> getStatisticsByCategory(
            @PathVariable String category) {

        log.info("Get statistics request for category: {}", category);

        StatusStatisticsResponse response = analyticsService.getStatisticsByCategory(category);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        log.info("Health check request");
        return ResponseEntity.ok("Status Service is running");
    }
}