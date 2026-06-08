package com.citizenfix.insights_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(
        name = "status-service",
        url = "http://localhost:8003",
        fallback = StatusServiceClientFallback.class
)
public interface StatusServiceClient {

    @GetMapping("/api/v1/statuses/analytics/statistics")
    ResponseEntity<String> getStatusStatistics();
}