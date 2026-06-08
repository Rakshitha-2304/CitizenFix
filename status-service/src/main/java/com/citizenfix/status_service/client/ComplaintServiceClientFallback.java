package com.citizenfix.status_service.client;

import com.citizenfix.status_service.dto.ComplaintDTO;
import com.citizenfix.status_service.dto.UpdateStatusDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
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

    @Override
    public ResponseEntity<ComplaintDTO> updateComplaintStatus(Long id, UpdateStatusDTO request) {
        log.warn("Complaint Service is down - updateComplaintStatus fallback triggered");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }
}