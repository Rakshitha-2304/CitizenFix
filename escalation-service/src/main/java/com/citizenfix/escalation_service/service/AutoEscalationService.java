package com.citizenfix.escalation_service.service;

import com.citizenfix.escalation_service.client.AssignmentServiceClient;
import com.citizenfix.escalation_service.client.ComplaintServiceClient;
import com.citizenfix.escalation_service.enums.EscalationLevel;
import com.citizenfix.escalation_service.enums.EscalationReason;
import com.citizenfix.escalation_service.model.Escalation;
import com.citizenfix.escalation_service.repository.EscalationRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class AutoEscalationService {

    private final EscalationRepository escalationRepository;
    private final ComplaintServiceClient complaintServiceClient;
    private final AssignmentServiceClient assignmentServiceClient;

    @Value("${app.escalation.auto-escalate-hours:24}")
    private int autoEscalateHours;


    @Scheduled(fixedDelayString = "${app.escalation.check-interval:1800000}",
            initialDelayString = "${app.escalation.initial-delay:60000}")
    @Transactional
    public void autoEscalateStuckComplaints() {
        log.info("Starting auto-escalation check");

        try {
            LocalDateTime threshold = LocalDateTime.now().minusHours(autoEscalateHours);
            log.info("Auto-escalation check completed. Threshold: {}", threshold);
        } catch (Exception ex) {
            log.error("Error in auto-escalation: {}", ex.getMessage(), ex);
        }
    }

    @Scheduled(fixedDelayString = "${app.escalation.responsive-check-interval:3600000}",
            initialDelayString = "${app.escalation.initial-delay:60000}")
    @Transactional
    public void autoEscalateUnresponsiveOfficials() {
        log.info("Starting unresponsive official check");

        try {
            LocalDateTime inactivityThreshold = LocalDateTime.now().minusHours(48);
            log.info("Unresponsive official check completed");
        } catch (Exception ex) {
            log.error("Error in unresponsive official check: {}", ex.getMessage(), ex);
        }
    }

    @Scheduled(fixedDelayString = "${app.escalation.deadline-check-interval:1800000}",
            initialDelayString = "${app.escalation.initial-delay:60000}")
    @Transactional
    public void autoEscalateExpiredDeadlines() {
        log.info("Starting deadline expiration check");

        try {
            // HIGH priority: 5 days
            // MEDIUM priority: 10 days
            // LOW priority: 15 days

            log.info("Deadline expiration check completed");
        } catch (Exception ex) {
            log.error("Error in deadline check: {}", ex.getMessage(), ex);
        }
    }

    private void createAutoEscalation(Long complaintId, EscalationLevel level,
                                      EscalationReason reason, String description) {
        try {
            Escalation escalation = Escalation.builder()
                    .complaintId(complaintId)
                    .escalationLevel(level)
                    .reason(reason)
                    .description(description)
                    .escalatedBy(0L)  // System escalation
                    .build();

            escalationRepository.save(escalation);
            log.info("Auto-escalation created for complaint: {}", complaintId);
        } catch (Exception ex) {
            log.error("Failed to create auto-escalation for complaint: {}: {}",
                    complaintId, ex.getMessage());
        }
    }
}
