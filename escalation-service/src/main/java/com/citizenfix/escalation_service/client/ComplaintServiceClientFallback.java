package com.citizenfix.escalation_service.client;

import com.citizenfix.escalation_service.dto.ComplaintDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ComplaintServiceClientFallback implements ComplaintServiceClient {

    @Override
    public ResponseEntity<ComplaintDTO> getComplaintById(Long id) {
        log.warn("Complaint Service is down - getComplaintById fallback triggered");
        return ResponseEntity.notFound().build();
    }
}