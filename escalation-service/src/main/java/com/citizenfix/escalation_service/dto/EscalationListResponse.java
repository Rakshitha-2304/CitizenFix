package com.citizenfix.escalation_service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EscalationListResponse {

    private List<EscalationResponse> escalations;
    private int currentPage;
    private int totalPages;
    private long totalElements;
    private int pageSize;

    public static EscalationListResponse fromPage(Page<EscalationResponse> page) {
        return EscalationListResponse.builder()
                .escalations(page.getContent())
                .currentPage(page.getNumber())
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .pageSize(page.getSize())
                .build();
    }
}