package com.citizenfix.escalation_service.dto;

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
public class EscalationHistoryResponse {

    private Long id;
    private Long escalationId;
    private Long complaintId;
    private String action;
    private EscalationStatus oldStatus;
    private EscalationStatus newStatus;
    private String remarks;
    private Long changedBy;
    private LocalDateTime changedAt;
}
