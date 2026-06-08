package com.citizenfix.status_service.service;

import com.citizenfix.status_service.enums.StatusChangeReason;
import com.citizenfix.status_service.event.ComplaintStatusUpdatedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaConsumerService {

    private final StatusService statusService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "complaint-status-updated-topic",
            groupId = "status-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeComplaintStatusUpdatedEvent(String message) {
        try {
            log.info("Received message: {}", message);
            ComplaintStatusUpdatedEvent event = objectMapper.readValue(message, ComplaintStatusUpdatedEvent.class);
            
            log.info("Processing complaint status updated event: Complaint ID: {}, Status: {} -> {}",
                    event.getComplaintId(), event.getOldStatus(), event.getNewStatus());
            
            statusService.createOrUpdateStatus(
                    event.getComplaintId(),
                    event.getNewStatus(),
                    null,
                    null,
                    null,
                    event.getAssignedOfficialId()
            );

            log.info("Complaint status updated successfully from Kafka event");
        } catch (Exception ex) {
            log.error("Error consuming complaint status updated event: {}", ex.getMessage(), ex);
        }
    }

    private StatusChangeReason determineReason(String oldStatus, String newStatus) {
        if ("OPEN".equals(oldStatus) && "ASSIGNED".equals(newStatus)) {
            return StatusChangeReason.AUTO_ASSIGNED;
        } else if ("ASSIGNED".equals(oldStatus) && "IN_PROGRESS".equals(newStatus)) {
            return StatusChangeReason.OFFICIAL_STARTED;
        } else if ("IN_PROGRESS".equals(oldStatus) && "RESOLVED".equals(newStatus)) {
            return StatusChangeReason.OFFICIAL_COMPLETED;
        } else if ("CLOSED".equals(newStatus)) {
            return StatusChangeReason.ADMIN_CLOSED;
        }
        return StatusChangeReason.OTHER;
    }
}