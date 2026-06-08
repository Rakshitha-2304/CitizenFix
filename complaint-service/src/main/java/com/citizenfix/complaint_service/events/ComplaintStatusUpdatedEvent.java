package com.citizenfix.complaint_service.events;

import com.citizenfix.complaint_service.enums.ComplaintStatus;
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
    private ComplaintStatus oldStatus;
    private ComplaintStatus newStatus;
    private Long assignedOfficialId;
    private LocalDateTime updatedAt;
    private String eventType="COMPLAINT_STATUS_UPDATED";
}
