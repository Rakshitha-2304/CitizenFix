package com.citizenfix.escalation_service.client;

import com.citizenfix.escalation_service.dto.AssignmentDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AssignmentServiceClientFallback implements AssignmentServiceClient {

    @Override
    public ResponseEntity<AssignmentDTO> getAssignmentByComplaintId(Long complaintId) {
        log.warn("Assignment Service is down - getAssignmentByComplaintId fallback triggered");
        return ResponseEntity.notFound().build();
    }
}
