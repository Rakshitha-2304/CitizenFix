package com.citizenfix.complaint_service.repository;

import com.citizenfix.complaint_service.enums.ComplaintCategory;
import com.citizenfix.complaint_service.enums.ComplaintPriority;
import com.citizenfix.complaint_service.enums.ComplaintStatus;
import com.citizenfix.complaint_service.model.Complaint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    Page<Complaint> findByCitizenId(Long citizenId, Pageable pageable);
    Page<Complaint> findByAssignedOfficialId(Long officialId, Pageable pageable);
    Page<Complaint> findByStatus (ComplaintStatus status,Pageable pageable);
    Page<Complaint> findByCategory(ComplaintCategory category, Pageable pageable);
    Page<Complaint> findByPriority(ComplaintPriority priority, Pageable pageable);
    Page<Complaint> findByLocationContainingIgnoreCase(String location, Pageable pageable);
    long countByStatus(ComplaintStatus status);
    long countByCategory(ComplaintCategory category);
    Page<Complaint> findByStatusAndCategory(ComplaintStatus status, ComplaintCategory category, Pageable pageable);
    Page<Complaint> findByStatusAndPriority(ComplaintStatus status, ComplaintPriority priority, Pageable pageable);
    Page<Complaint> findByAssignedOfficialIdAndStatus(Long officialId, ComplaintStatus status, Pageable pageable);
}
