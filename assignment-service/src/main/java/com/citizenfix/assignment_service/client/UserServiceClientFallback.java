package com.citizenfix.assignment_service.client;

import com.citizenfix.assignment_service.dto.UserDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class UserServiceClientFallback implements UserServiceClient {

    @Override
    public ResponseEntity<List<UserDTO>> getOfficialsByCategory(String category) {
        log.warn("User Service is down - getOfficialsByCategory fallback triggered");
        return ResponseEntity.ok(List.of());
    }

    @Override
    public ResponseEntity<UserDTO> getUserById(Long id) {
        log.warn("User Service is down - getUserById fallback triggered");
        return ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<Boolean> verifyUserRole(Long id, String role) {
        log.warn("User Service is down - verifyUserRole fallback triggered");
        return ResponseEntity.ok(false);
    }

    @Override
    public ResponseEntity<List<UserDTO>> getAvailableOfficials() {
        log.warn("User Service is down - getAvailableOfficials fallback triggered");
        return ResponseEntity.ok(List.of());
    }
}