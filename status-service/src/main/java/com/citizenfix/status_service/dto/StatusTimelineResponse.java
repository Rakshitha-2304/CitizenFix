package com.citizenfix.status_service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StatusTimelineResponse {

    private Long complaintId;
    private String currentStatus;
    private LocalDateTime createdAt;
    private LocalDateTime lastUpdatedAt;
    private int totalStatusChanges;
    private List<StatusHistoryResponse> timeline;
}
