package com.citizenfix.escalation_service.client;

import com.citizenfix.escalation_service.dto.AssignmentDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "assignment-service",
        url = "http://localhost:8002",
        fallback = AssignmentServiceClientFallback.class
)
public interface AssignmentServiceClient {

    @GetMapping("/api/v1/assignments/complaint/{complaintId}")
    ResponseEntity<AssignmentDTO> getAssignmentByComplaintId(@PathVariable Long complaintId);
}