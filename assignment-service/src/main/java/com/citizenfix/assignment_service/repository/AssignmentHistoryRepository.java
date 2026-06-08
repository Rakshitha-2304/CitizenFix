package com.citizenfix.assignment_service.repository;

import com.citizenfix.assignment_service.model.AssignmentHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AssignmentHistoryRepository extends JpaRepository<AssignmentHistory, Long> {

    Page<AssignmentHistory> findByAssignmentId(Long assignmentId, Pageable pageable);

    Page<AssignmentHistory> findByComplaintId(Long complaintId, Pageable pageable);

    Page<AssignmentHistory> findByFromOfficialId(Long officialId, Pageable pageable);
}
