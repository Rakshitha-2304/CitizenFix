package com.citizenfix.assignment_service.event;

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
    private String category;
    private String priority;
    private Long citizenId;
    private LocalDateTime createdAt;
    private String eventType;
}