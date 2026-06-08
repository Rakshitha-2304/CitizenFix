package com.citizenfix.assignment_service.client;

import com.citizenfix.assignment_service.dto.ComplaintDTO;
import com.citizenfix.assignment_service.dto.UpdateComplaintRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@FeignClient(
        name = "complaint-service",
        fallback = ComplaintServiceClientFallback.class
)
public interface ComplaintServiceClient {

    @GetMapping("/api/v1/complaints/{id}")
    ResponseEntity<ComplaintDTO> getComplaintById(@PathVariable Long id);

    @PutMapping("/api/v1/complaints/{id}/assign-official")
    ResponseEntity<ComplaintDTO> assignOfficial(
            @PathVariable Long id,
            @RequestParam Long officialId
    );

    @PutMapping("/api/v1/complaints/{id}/status")
    ResponseEntity<ComplaintDTO> updateComplaintStatus(
            @PathVariable Long id,
            @RequestBody UpdateComplaintRequest request
    );
}