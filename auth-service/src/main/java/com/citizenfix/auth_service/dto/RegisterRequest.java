package com.citizenfix.auth_service.dto;

import com.citizenfix.auth_service.enums.Role;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "Username is required")
    @Pattern(
            regexp = "^[a-zA-Z0-9._]{4,20}$",
            message = "Username must be 4-20 characters and can contain letters, numbers, dot and underscore"
    )
    private String username;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password is required")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "Password must contain at least 8 characters, one uppercase letter, one lowercase letter, one digit, and one special character"
    )
    private String password;

    @NotBlank(message = "Confirm password is required")
    private String confirmPassword;

    @NotBlank(message = "Name is required")
    @Pattern(
            regexp = "^[A-Za-z ]{3,50}$",
            message = "Name must contain only alphabets and spaces"
    )
    private String name;

    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^[6-9]\\d{9}$",
            message = "Invalid Indian phone number"
    )
    private String phone;

    @NotNull(message = "Role is required")
    private Role role;

    // Required only for OFFICIAL role
    private String category;

    private String assignedWard;

    @AssertTrue(message = "Passwords do not match")
    public boolean isPasswordMatching() {
        if (password == null || confirmPassword == null) {
            return false;
        }
        return password.equals(confirmPassword);
    }

    @AssertTrue(message = "Category and Assigned Ward are required for OFFICIAL role")
    public boolean isOfficialDetailsValid() {
        if (role == Role.OFFICIAL) {
            return category != null && !category.isBlank()
                    && assignedWard != null && !assignedWard.isBlank();
        }
        return true;
    }
}
