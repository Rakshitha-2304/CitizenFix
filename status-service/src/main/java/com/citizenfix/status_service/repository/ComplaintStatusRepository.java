package com.citizenfix.status_service.repository;

import com.citizenfix.status_service.model.ComplaintStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ComplaintStatusRepository extends JpaRepository<ComplaintStatus, Long> {

    Optional<ComplaintStatus> findByComplaintId(Long complaintId);

    Page<ComplaintStatus> findByCurrentStatus(String status, Pageable pageable);

    Page<ComplaintStatus> findByCategory(String category, Pageable pageable);

    Page<ComplaintStatus> findByAssignedOfficialId(Long officialId, Pageable pageable);

    Page<ComplaintStatus> findByCitizenId(Long citizenId, Pageable pageable);

    Page<ComplaintStatus> findByCurrentStatusAndCategory(String status, String category, Pageable pageable);

    long countByCurrentStatus(String status);

    long countByCategory(String category);

    boolean existsByComplaintId(Long complaintId);
}
