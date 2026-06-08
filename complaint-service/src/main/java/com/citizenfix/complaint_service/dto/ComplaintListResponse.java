package com.citizenfix.complaint_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintListResponse {
    private List<ComplaintResponse> complaints;
    private int currentPage;
    private int totalPages;
    private long totalElements;
    private int pageSize;

    public static ComplaintListResponse formPage(Page<ComplaintResponse> page){
        return ComplaintListResponse.builder()
                .complaints(page.getContent())
                .currentPage(page.getNumber())
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .pageSize(page.getSize())
                .build();

    }
}
