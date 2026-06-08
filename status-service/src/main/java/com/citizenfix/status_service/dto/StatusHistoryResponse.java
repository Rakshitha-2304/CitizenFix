package com.citizenfix.status_service.dto;

import com.citizenfix.status_service.enums.StatusChangeReason;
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
public class StatusHistoryResponse {

    private Long id;
    private Long complaintId;
    private String oldStatus;
    private String newStatus;
    private StatusChangeReason reason;
    private String changedBy;
    private Long changedByUserId;
    private String remarks;
    private LocalDateTime changedAt;
}
