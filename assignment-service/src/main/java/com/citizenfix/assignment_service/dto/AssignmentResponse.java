package com.citizenfix.assignment_service.dto;

import com.citizenfix.assignment_service.enums.AssignmentStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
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
public class AssignmentResponse {
    private Long id;
    private Long complaintId;
    private Long assignedOfficialId;
    private Long previousOfficialId;
    private AssignmentStatus status;
    private String category;
    private String remarks;
    private LocalDateTime assignedAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime rejectedAt;
    private LocalDateTime reassignedAt;
    private LocalDateTime completedAt;
}
