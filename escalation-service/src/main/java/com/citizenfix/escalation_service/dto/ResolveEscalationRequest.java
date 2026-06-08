package com.citizenfix.escalation_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResolveEscalationRequest {

    @NotBlank(message = "Resolution notes are required")
    @Size(min = 10, max = 1000, message = "Notes must be between 10 and 1000 characters")
    private String resolutionNotes;
}
