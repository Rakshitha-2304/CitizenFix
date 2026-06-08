package com.citizenfix.escalation_service.repository;

import com.citizenfix.escalation_service.model.EscalationHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EscalationHistoryRepository extends JpaRepository<EscalationHistory, Long> {

    Page<EscalationHistory> findByEscalationId(Long escalationId, Pageable pageable);

    Page<EscalationHistory> findByComplaintId(Long complaintId, Pageable pageable);

    Page<EscalationHistory> findByChangedBy(Long userId, Pageable pageable);

    long countByEscalationId(Long escalationId);
}