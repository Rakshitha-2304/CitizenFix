package com.citizenfix.escalation_service.dto;

import com.citizenfix.escalation_service.enums.EscalationLevel;
import com.citizenfix.escalation_service.enums.EscalationReason;
import jakarta.validation.constraints.Min;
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
public class EscalationRequest {

    @NotNull(message = "Complaint ID is required")
    @Min(value = 1, message = "Complaint ID must be greater than 0")
    private Long complaintId;

    @NotNull(message = "Escalation level is required")
    private EscalationLevel escalationLevel;

    @NotNull(message = "Escalation reason is required")
    private EscalationReason reason;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 1000, message = "Description must be between 10 and 1000 characters")
    private String description;
}
