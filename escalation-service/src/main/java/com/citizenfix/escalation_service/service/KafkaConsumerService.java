package com.citizenfix.escalation_service.service;

import com.citizenfix.escalation_service.event.ComplaintStatusUpdatedEvent;
import com.citizenfix.escalation_service.repository.EscalationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaConsumerService {

    private final EscalationRepository escalationRepository;

    @KafkaListener(
            topics = "complaint-status-updated-topic",
            groupId = "escalation-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeComplaintStatusUpdatedEvent(ComplaintStatusUpdatedEvent event) {
        try {
            log.info("Received complaint status updated event: Complaint ID: {}, Status: {} -> {}",
                    event.getComplaintId(), event.getOldStatus(), event.getNewStatus());
            checkForAutoEscalation(event);
            log.info("Complaint status event processed successfully");
        } catch (Exception ex) {
            log.error("Error consuming complaint status updated event: {}",
                    ex.getMessage(), ex);
        }
    }

    private void checkForAutoEscalation(ComplaintStatusUpdatedEvent event) {
        if (escalationRepository.existsByComplaintId(event.getComplaintId())) {
            log.debug("Complaint already escalated: {}", event.getComplaintId());
            return;
        }
        if ("OPEN".equals(event.getOldStatus()) && "ASSIGNED".equals(event.getNewStatus())) {
            log.debug("Complaint status changed to ASSIGNED - no escalation needed");
        } else if ("ASSIGNED".equals(event.getOldStatus()) &&
                "IN_PROGRESS".equals(event.getNewStatus())) {
            log.debug("Complaint status changed to IN_PROGRESS - no escalation needed");
        }
    }
}
