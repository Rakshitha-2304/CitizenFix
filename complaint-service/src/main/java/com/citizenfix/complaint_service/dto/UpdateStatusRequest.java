package com.citizenfix.complaint_service.dto;

import com.citizenfix.complaint_service.enums.ComplaintStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateStatusRequest {
    @NotNull(message = "Status is required")
    private ComplaintStatus status;

    private String remarks;
}
