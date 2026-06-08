package com.citizenfix.assignment_service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ComplaintDTO {

    @NotNull(message="Complaint ID is required")
    @Min(value=1, message="ID must be greater than 0")
    private Long id;

    @NotBlank(message="Title is required")
    @Size(min=5, max=100, message="Title must be between 5-100 characters")
    private String title;

    @NotBlank(message="Description is required")
    @Size(min=10, max=1000, message="Description must be between 10-1000 characters")
    private String description;

    @NotBlank(message="Location is required")
    private String location;

    @NotNull(message="Latitude is required")
    @DecimalMin(value="-90.0", message="Latitude must be between -90 and 90")
    @DecimalMax(value="90.0", message="Latitude must be between -90 and 90")
    private Double latitude;

    @NotNull(message="Longitude is required")
    @DecimalMin(value="-180.0", message="Latitude must be between -180 and 180")
    @DecimalMax(value="180.0", message="Latitude must be between -180 and 180")
    private Double longitude;

    @NotBlank(message="Category is required")
    private String category;

    @NotBlank(message="Priority is required")
    private String priority;

    @NotBlank(message="Status is required")
    private String status;

    @NotNull(message="Citizen ID is required")
    @Min(value=1, message="Citizen ID must be greater than 0")
    private Long citizenId;

    @Min(value=1, message="Official ID must be greater than 0")
    private Long assignedOfficialId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
