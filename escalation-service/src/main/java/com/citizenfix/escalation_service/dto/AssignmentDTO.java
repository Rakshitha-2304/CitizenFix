package com.citizenfix.escalation_service.dto;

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
public class AssignmentDTO {

    private Long id;
    private Long complaintId;
    private Long assignedOfficialId;
    private String status;
    private String category;
    private LocalDateTime assignedAt;
}
