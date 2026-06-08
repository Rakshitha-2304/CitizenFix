package com.citizenfix.escalation_service.mapper;

import com.citizenfix.escalation_service.dto.EscalationHistoryResponse;
import com.citizenfix.escalation_service.dto.EscalationResponse;
import com.citizenfix.escalation_service.model.Escalation;
import com.citizenfix.escalation_service.model.EscalationHistory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EscalationMapper {

    public EscalationResponse escalationToResponse(Escalation escalation) {
        return EscalationResponse.builder()
                .id(escalation.getId())
                .complaintId(escalation.getComplaintId())
                .escalationLevel(escalation.getEscalationLevel())
                .reason(escalation.getReason())
                .status(escalation.getStatus())
                .escalatedBy(escalation.getEscalatedBy())
                .assignedToUser(escalation.getAssignedToUser())
                .description(escalation.getDescription())
                .resolutionNotes(escalation.getResolutionNotes())
                .escalatedAt(escalation.getEscalatedAt())
                .acknowledgedAt(escalation.getAcknowledgedAt())
                .resolvedAt(escalation.getResolvedAt())
                .createdAt(escalation.getCreatedAt())
                .updatedAt(escalation.getUpdatedAt())
                .build();
    }

    public EscalationHistoryResponse historyToResponse(EscalationHistory history) {
        return EscalationHistoryResponse.builder()
                .id(history.getId())
                .escalationId(history.getEscalationId())
                .complaintId(history.getComplaintId())
                .action(history.getAction())
                .oldStatus(history.getOldStatus())
                .newStatus(history.getNewStatus())
                .remarks(history.getRemarks())
                .changedBy(history.getChangedBy())
                .changedAt(history.getChangedAt())
                .build();
    }
}