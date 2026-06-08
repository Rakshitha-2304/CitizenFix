package com.citizenfix.status_service.client;

import com.citizenfix.status_service.dto.ComplaintDTO;
import com.citizenfix.status_service.dto.UpdateStatusDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "complaint-service",
        fallback = ComplaintServiceClientFallback.class
)
public interface ComplaintServiceClient {

    @GetMapping("/api/v1/complaints/{id}")
    ResponseEntity<ComplaintDTO> getComplaintById(@PathVariable Long id);

    @PutMapping("/api/v1/complaints/{id}/status")
    ResponseEntity<ComplaintDTO> updateComplaintStatus(
            @PathVariable Long id,
            @RequestBody UpdateStatusDTO request
    );
}
