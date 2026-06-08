package com.citizenfix.escalation_service.dto;

import com.citizenfix.escalation_service.enums.EscalationLevel;
import com.citizenfix.escalation_service.enums.EscalationReason;
import com.citizenfix.escalation_service.enums.EscalationStatus;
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
public class EscalationResponse {

    private Long id;
    private Long complaintId;
    private EscalationLevel escalationLevel;
    private EscalationReason reason;
    private EscalationStatus status;
    private Long escalatedBy;
    private Long assignedToUser;
    private String description;
    private String resolutionNotes;
    private LocalDateTime escalatedAt;
    private LocalDateTime acknowledgedAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}