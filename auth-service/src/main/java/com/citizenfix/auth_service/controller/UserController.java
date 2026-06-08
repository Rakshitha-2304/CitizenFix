package com.citizenfix.auth_service.controller;

import com.citizenfix.auth_service.dto.UserResponse;
import com.citizenfix.auth_service.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

import com.citizenfix.auth_service.dto.UpdateProfileRequest;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/profile/{userId}")
    public ResponseEntity<UserResponse> getProfile(@PathVariable Long userId){
        UserResponse response = userService.getProfile(userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile/{userId}")
    public ResponseEntity<UserResponse> updateProfile(
            @PathVariable Long userId, 
            @Valid @RequestBody UpdateProfileRequest request){
        UserResponse response=userService.updateProfile(userId, request);
        return ResponseEntity.ok(response);
    }
}
