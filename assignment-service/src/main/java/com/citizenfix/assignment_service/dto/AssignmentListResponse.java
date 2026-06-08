package com.citizenfix.assignment_service.dto;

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
public class AssignmentListResponse {
    private List<AssignmentResponse> assignments;
    private int currentPage;
    private int totalPages;
    private long totalElements;
    private int pageSize;

    public static AssignmentListResponse fromPage(Page<AssignmentResponse> page) {
        return AssignmentListResponse.builder()
                .assignments(page.getContent())
                .currentPage(page.getNumber())
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .pageSize(page.getSize())
                .build();
    }
}
