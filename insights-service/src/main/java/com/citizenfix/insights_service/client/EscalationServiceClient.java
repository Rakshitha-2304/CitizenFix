package com.citizenfix.insights_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(
        name = "escalation-service",
        url = "http://localhost:8004",
        fallback = EscalationServiceClientFallback.class
)
public interface EscalationServiceClient {

    @GetMapping("/api/v1/escalations/all?page=0&size=1")
    ResponseEntity<String> getAllEscalations();
}