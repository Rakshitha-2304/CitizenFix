package com.citizenfix.escalation_service.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintStatusUpdatedEvent {

    private Long complaintId;
    private String oldStatus;
    private String newStatus;
    private Long assignedOfficialId;
    private LocalDateTime updatedAt;
    private String eventType;
}