package com.citizenfix.assignment_service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserDTO {

    @NotNull(message="User ID is required")
    private Long id;

    @NotBlank(message="Username is required")
    private String username;

    @NotBlank(message="Email is required")
    private String email;

    @NotBlank(message="Name is required")
    private String name;

    @NotBlank(message="Phone is required")
    private String phone;

    @NotBlank(message="Role is required")
    private String role;

    @NotBlank(message="Status is required")
    private String status;

    private String category;

    private String assignedWard;

    @Min(value=0, message="Workload cannot be negative")
    private int currentWorkload;
}
