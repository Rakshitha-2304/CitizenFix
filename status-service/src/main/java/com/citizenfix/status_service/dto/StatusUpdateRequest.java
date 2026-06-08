package com.citizenfix.status_service.dto;

import com.citizenfix.status_service.enums.StatusChangeReason;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatusUpdateRequest {

    @NotBlank(message = "New status is required")
    private String newStatus;

    @NotNull(message = "Reason is required")
    private StatusChangeReason reason;

    @Size(min = 5, max = 500, message = "Remarks must be between 5 and 500 characters")
    private String remarks;
}
