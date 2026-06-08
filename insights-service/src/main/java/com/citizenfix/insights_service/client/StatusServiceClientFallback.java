package com.citizenfix.insights_service.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StatusServiceClientFallback implements StatusServiceClient {

    @Override
    public ResponseEntity<String> getStatusStatistics() {
        log.warn("Status Service is down");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("Status Service is down");
    }
}