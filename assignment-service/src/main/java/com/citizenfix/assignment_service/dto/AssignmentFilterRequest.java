package com.citizenfix.assignment_service.dto;

import com.citizenfix.assignment_service.enums.AssignmentStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignmentFilterRequest {
    @Min(value = 1, message = "Official ID must be greater than 0")
    private Long officialId;

    @Min(value = 1, message = "Complaint ID must be greater than 0")
    private Long complaintId;

    private AssignmentStatus status;

    private String category;

    @Min(value = 0, message = "Page number cannot be negative")
    @Builder.Default
    private int page = 0;

    @Min(value = 1, message = "Page size must be at least 1")
    @Max(value = 100, message = "Page size cannot exceed 100")
    @Builder.Default
    private int size = 10;

    @Builder.Default
    private String sortBy = "assignedAt";

    @Builder.Default
    private String sortDirection = "DESC";
}
