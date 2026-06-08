package com.citizenfix.status_service.dto;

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
public class StatusListResponse {

    private List<StatusResponse> statuses;
    private int currentPage;
    private int totalPages;
    private long totalElements;
    private int pageSize;

    public static StatusListResponse fromPage(Page<StatusResponse> page) {
        return StatusListResponse.builder()
                .statuses(page.getContent())
                .currentPage(page.getNumber())
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .pageSize(page.getSize())
                .build();
    }
}