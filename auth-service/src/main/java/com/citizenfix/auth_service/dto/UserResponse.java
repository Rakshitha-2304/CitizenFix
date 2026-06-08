package com.citizenfix.auth_service.dto;

import com.citizenfix.auth_service.enums.Role;
import com.citizenfix.auth_service.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private String name;
    private String phone;
    private Role role;
    private UserStatus status;
    private String category;
    private String assignedWard;
}
