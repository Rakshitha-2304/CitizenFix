package com.citizenfix.status_service.repository;

import com.citizenfix.status_service.model.ComplaintStatusHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ComplaintStatusHistoryRepository extends JpaRepository<ComplaintStatusHistory, Long> {

    Page<ComplaintStatusHistory> findByComplaintId(Long complaintId, Pageable pageable);

    Page<ComplaintStatusHistory> findByChangedByUserId(Long userId, Pageable pageable);

    long countByComplaintId(Long complaintId);
}