package com.citizenfix.insights_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(
        name = "complaint-service",
        url = "http://localhost:8001",
        fallback = ComplaintServiceClientFallback.class
)
public interface ComplaintServiceClient {

    @GetMapping("/api/v1/complaints/all?page=0&size=1")
    ResponseEntity<String> getAllComplaints();
}