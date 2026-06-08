package com.citizenfix.escalation_service.controller;

import com.citizenfix.escalation_service.config.UserPrincipal;
import com.citizenfix.escalation_service.dto.EscalationListResponse;
import com.citizenfix.escalation_service.dto.EscalationRequest;
import com.citizenfix.escalation_service.dto.EscalationResponse;
import com.citizenfix.escalation_service.dto.ResolveEscalationRequest;
import com.citizenfix.escalation_service.enums.EscalationLevel;
import com.citizenfix.escalation_service.enums.EscalationStatus;
import com.citizenfix.escalation_service.service.EscalationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/escalations")
@Slf4j
@RequiredArgsConstructor
public class EscalationController {

    private final EscalationService escalationService;

    private Long getUserIdFromAuth(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal principal) {
            return principal.getId();
        }
        return null;
    }
    @PostMapping
    @PreAuthorize("hasRole('CITIZEN') or hasRole('ADMIN') or hasRole('OFFICIAL')")
    public ResponseEntity<EscalationResponse> createEscalation(
            @Valid @RequestBody EscalationRequest request,
            Authentication authentication) {

        Long userId = getUserIdFromAuth(authentication);
        log.info("Create escalation request from user: {}", userId);

        EscalationResponse response = escalationService.createEscalation(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<EscalationResponse> getEscalationById(@PathVariable Long id) {
        log.info("Get escalation request for ID: {}", id);

        EscalationResponse response = escalationService.getEscalationById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/complaint/{complaintId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<EscalationResponse> getEscalationByComplaintId(
            @PathVariable Long complaintId) {

        log.info("Get escalation request for complaint ID: {}", complaintId);

        EscalationResponse response = escalationService.getEscalationByComplaintId(complaintId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/acknowledge")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OFFICIAL')")
    public ResponseEntity<EscalationResponse> acknowledgeEscalation(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = getUserIdFromAuth(authentication);
        log.info("Acknowledge escalation request for ID: {}", id);

        EscalationResponse response = escalationService.acknowledgeEscalation(id, userId);
        return ResponseEntity.ok(response);
    }


    @PostMapping("/{id}/investigate")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OFFICIAL')")
    public ResponseEntity<EscalationResponse> investigateEscalation(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = getUserIdFromAuth(authentication);
        log.info("Investigate escalation request for ID: {}", id);

        EscalationResponse response = escalationService.investigateEscalation(id, userId);
        return ResponseEntity.ok(response);
    }


    @PutMapping("/{id}/resolve")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OFFICIAL')")
    public ResponseEntity<EscalationResponse> resolveEscalation(
            @PathVariable Long id,
            @Valid @RequestBody ResolveEscalationRequest request,
            Authentication authentication) {

        Long userId = getUserIdFromAuth(authentication);
        log.info("Resolve escalation request for ID: {}", id);

        EscalationResponse response = escalationService.resolveEscalation(id, request, userId);
        return ResponseEntity.ok(response);
    }


    @PostMapping("/{id}/close")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EscalationResponse> closeEscalation(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = getUserIdFromAuth(authentication);
        log.info("Close escalation request for ID: {}", id);

        EscalationResponse response = escalationService.closeEscalation(id, userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EscalationListResponse> getEscalationsByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Get escalations by status: {}", status);

        EscalationStatus escalationStatus = EscalationStatus.valueOf(status.toUpperCase());
        EscalationListResponse response = escalationService
                .getEscalationsByStatus(escalationStatus, page, size);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/level/{level}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EscalationListResponse> getEscalationsByLevel(
            @PathVariable String level,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Get escalations by level: {}", level);

        EscalationLevel escalationLevel = EscalationLevel.valueOf(level.toUpperCase());
        EscalationListResponse response = escalationService
                .getEscalationsByLevel(escalationLevel, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-escalations")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OFFICIAL')")
    public ResponseEntity<EscalationListResponse> getMyEscalations(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long userId = getUserIdFromAuth(authentication);
        log.info("Get my escalations request from user: {}", userId);

        EscalationListResponse response = escalationService
                .getEscalationsAssignedToUser(userId, page, size);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EscalationListResponse> getAllEscalations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Get all escalations request");

        EscalationListResponse response = escalationService.getAllEscalations(page, size);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/health")
    public ResponseEntity<String> health() {
        log.info("Health check request");
        return ResponseEntity.ok("Escalation Service is running");
    }
}
