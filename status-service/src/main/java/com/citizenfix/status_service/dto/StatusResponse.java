package com.citizenfix.status_service.dto;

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
public class StatusResponse {

    private Long id;
    private Long complaintId;
    private String currentStatus;
    private String category;
    private String priority;
    private Long citizenId;
    private Long assignedOfficialId;
    private LocalDateTime statusUpdatedAt;
    private String lastUpdatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
