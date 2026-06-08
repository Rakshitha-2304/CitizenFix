package com.citizenfix.escalation_service.client;

import com.citizenfix.escalation_service.dto.ComplaintDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "complaint-service",
        url = "http://localhost:8001",
        fallback = ComplaintServiceClientFallback.class
)
public interface ComplaintServiceClient {

    @GetMapping("/api/v1/complaints/{id}")
    ResponseEntity<ComplaintDTO> getComplaintById(@PathVariable Long id);
}