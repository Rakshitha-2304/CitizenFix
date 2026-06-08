package com.citizenfix.assignment_service.client;


import com.citizenfix.assignment_service.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(
        name = "auth-service",
        fallback = UserServiceClientFallback.class
)
public interface UserServiceClient {
    @GetMapping("/api/v1/users/officials/category/{category}")
    ResponseEntity<List<UserDTO>> getOfficialsByCategory(@PathVariable String category);

    @GetMapping("/api/v1/users/{id}")
    ResponseEntity<UserDTO> getUserById(@PathVariable Long id);

    @GetMapping("/api/v1/users/{id}/verify-role")
    ResponseEntity<Boolean> verifyUserRole(
            @PathVariable Long id,
            @RequestParam String role
    );

    @GetMapping("/api/v1/users/officials/available")
    ResponseEntity<List<UserDTO>> getAvailableOfficials();
}
