package com.citizenfix.status_service.mapper;

import com.citizenfix.status_service.dto.StatusHistoryResponse;
import com.citizenfix.status_service.dto.StatusResponse;
import com.citizenfix.status_service.model.ComplaintStatus;
import com.citizenfix.status_service.model.ComplaintStatusHistory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StatusMapper {

    public StatusResponse statusToResponse(ComplaintStatus status) {
        return StatusResponse.builder()
                .id(status.getId())
                .complaintId(status.getComplaintId())
                .currentStatus(status.getCurrentStatus())
                .category(status.getCategory())
                .priority(status.getPriority())
                .citizenId(status.getCitizenId())
                .assignedOfficialId(status.getAssignedOfficialId())
                .statusUpdatedAt(status.getStatusUpdatedAt())
                .lastUpdatedBy(status.getLastUpdatedBy())
                .createdAt(status.getCreatedAt())
                .updatedAt(status.getUpdatedAt())
                .build();
    }

    public StatusHistoryResponse historyToResponse(ComplaintStatusHistory history) {
        return StatusHistoryResponse.builder()
                .id(history.getId())
                .complaintId(history.getComplaintId())
                .oldStatus(history.getOldStatus())
                .newStatus(history.getNewStatus())
                .reason(history.getReason())
                .changedBy(history.getChangedBy())
                .changedByUserId(history.getChangedByUserId())
                .remarks(history.getRemarks())
                .changedAt(history.getChangedAt())
                .build();
    }
}
