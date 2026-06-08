package com.citizenfix.assignment_service.repository;

import com.citizenfix.assignment_service.enums.AssignmentStatus;
import com.citizenfix.assignment_service.model.Assignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    Optional<Assignment> findByComplaintId(Long complaintId);

    Page<Assignment> findByAssignedOfficialId(Long officialId, Pageable pageable);

    Page<Assignment> findByStatus(AssignmentStatus status, Pageable pageable);

    Page<Assignment> findByCategory(String category, Pageable pageable);

    Page<Assignment> findByAssignedOfficialIdAndStatus(Long officialId, AssignmentStatus status, Pageable pageable);

    Page<Assignment> findByCategoryAndStatus(String category, AssignmentStatus status, Pageable pageable);

    long countByAssignedOfficialIdAndStatus(Long officialId, AssignmentStatus status);

    long countByAssignedOfficialIdAndStatusIn(Long officialId, java.util.Collection<AssignmentStatus> statuses);

    boolean existsByComplaintId(Long complaintId);

    long countByCategory(String category);
}