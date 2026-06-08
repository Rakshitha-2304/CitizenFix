package com.citizenfix.insights_service.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EscalationServiceClientFallback implements EscalationServiceClient {

    @Override
    public ResponseEntity<String> getAllEscalations() {
        log.warn("Escalation Service is down");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("Escalation Service is down");
    }
}