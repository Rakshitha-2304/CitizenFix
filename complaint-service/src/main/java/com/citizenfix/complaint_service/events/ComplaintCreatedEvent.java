package com.citizenfix.complaint_service.events;

import com.citizenfix.complaint_service.enums.ComplaintCategory;
import com.citizenfix.complaint_service.enums.ComplaintPriority;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintCreatedEvent {
    private Long complaintId;
    private String title;
    private String description;
    private String location;
    private Double latitude;
    private Double longitude;
    private ComplaintCategory category;
    private ComplaintPriority priority;
    private Long citizenId;
    private LocalDateTime createdAt;
    private String eventType="COMPLAINT_CREATED";
}
