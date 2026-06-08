package com.citizenfix.complaint_service.controller;

import com.citizenfix.complaint_service.config.UserPrincipal;
import com.citizenfix.complaint_service.dto.*;
import com.citizenfix.complaint_service.service.ComplaintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/v1/complaints")
@Slf4j
@RequiredArgsConstructor
public class ComplaintController {
    private final ComplaintService complaintService;

    @PostMapping
    @PreAuthorize("hasRole('CITIZEN') or hasRole('ADMIN')")
    public ResponseEntity<ComplaintResponse> createComplaint(
            @Valid @RequestBody CreateComplaintRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        
        Long citizenId = principal.getId();
        log.info("Create complaint request from citizen: {}", citizenId);

        ComplaintResponse response = complaintService.createComplaint(request, citizenId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ComplaintResponse> getComplaintById(@PathVariable Long id){
        log.info("Get complaint request for complaint ID: {}", id);
        ComplaintResponse response=complaintService.getComplaintById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-complaints")
    @PreAuthorize("hasRole('CITIZEN') or hasRole('OFFICIAL')")
    public ResponseEntity<ComplaintListResponse> getMyComplaints(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size){
        
        Long userId = principal.getId();
        log.info("Get my complaints request from user: {}", userId);

        ComplaintListResponse response = complaintService.getMyComplaints(userId, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/assigned")
    @PreAuthorize("hasRole('OFFICIAL') or hasRole('ADMIN')")
    public ResponseEntity<ComplaintListResponse> getAssignedComplaints(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size){
        
        Long officialId = principal.getId();
        log.info("Get assigned complaints request from official: {}", officialId);

        ComplaintListResponse response = complaintService.getAssignedComplaints(officialId, page, size);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ComplaintListResponse> getAllComplaints(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size){
        log.info("Get all complaints request - Page: {}, Size: {}", page, size);
        ComplaintListResponse response=complaintService.getAllComplaints(page, size);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('OFFICIAL') or hasRole('ADMIN')")
    public ResponseEntity<ComplaintResponse> updateComplaintStatus(
            @PathVariable Long id, 
            @Valid @RequestBody UpdateStatusRequest request,
            @AuthenticationPrincipal UserPrincipal principal){
        
        Long userId = principal.getId();
        String userRole = principal.getRole();
        log.info("Update complaint status request for complaint ID: {} by user: {} with role: {}", id, userId, userRole);
        
        ComplaintResponse response = complaintService.updateComplaintStatus(id, request, userId, userRole);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/filter")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ComplaintListResponse> filterComplaints(
            @Valid @RequestBody ComplaintFilterRequest filter
            ){
        log.info("Filter complaints request with filters: {}", filter);
        ComplaintListResponse response=complaintService.filterComplaints(filter);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health(){
        log.info("Health check request");
        return ResponseEntity.ok("Complaint Service is running");
    }
}
