package com.citizenfix.assignment_service.dto;

import jakarta.validation.constraints.Min;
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
public class ReassignRequest {
    @NotNull(message = "New official ID is required")
    @Min(value = 1, message = "Official ID must be greater than 0")
    private Long newOfficialId;

    @Size(min = 5, max = 500, message = "Reason must be between 5 and 500 characters")
    private String reason;
}
