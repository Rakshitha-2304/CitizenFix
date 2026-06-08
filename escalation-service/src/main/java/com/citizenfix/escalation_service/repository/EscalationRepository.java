package com.citizenfix.escalation_service.repository;

import com.citizenfix.escalation_service.enums.EscalationLevel;
import com.citizenfix.escalation_service.enums.EscalationStatus;
import com.citizenfix.escalation_service.model.Escalation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface EscalationRepository extends JpaRepository<Escalation, Long> {

    Optional<Escalation> findByComplaintId(Long complaintId);

    Page<Escalation> findByStatus(EscalationStatus status, Pageable pageable);

    Page<Escalation> findByEscalationLevel(EscalationLevel level, Pageable pageable);

    Page<Escalation> findByAssignedToUser(Long userId, Pageable pageable);

    Page<Escalation> findByEscalatedBy(Long userId, Pageable pageable);

    Page<Escalation> findByStatusAndEscalationLevel(
            EscalationStatus status, EscalationLevel level, Pageable pageable);

    long countByStatus(EscalationStatus status);

    long countByEscalationLevel(EscalationLevel level);

    Page<Escalation> findByEscalatedAtBetween(
            LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    boolean existsByComplaintId(Long complaintId);
}