package com.citizenfix.complaint_service.dto;

import com.citizenfix.complaint_service.enums.ComplaintCategory;
import com.citizenfix.complaint_service.enums.ComplaintPriority;
import com.citizenfix.complaint_service.enums.ComplaintStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintFilterRequest {
    private ComplaintStatus status;
    private ComplaintPriority priority;
    private ComplaintCategory category;
    private Long citizenId;
    private Long assignedOfficialId;
    private String location;
    private int page=0;
    private int size=10;
    private String sortBy="createdAt";
    private String sortDirection="DESC";
}
