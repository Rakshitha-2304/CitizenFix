package com.citizenfix.complaint_service.dto;

import com.citizenfix.complaint_service.enums.ComplaintCategory;
import com.citizenfix.complaint_service.enums.ComplaintPriority;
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
public class ComplaintResponse {
    private Long id;
    private String title;
    private String description;
    private String location;
    private Double latitude;
    private Double longitude;
    private ComplaintCategory category;
    private ComplaintPriority priority;
    private ComplaintStatus status;
    private Long citizenId;
    private Long assignedOfficialId;
    private String attachmentUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
}
