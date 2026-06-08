package com.citizenfix.assignment_service.service;

import com.citizenfix.assignment_service.event.ComplaintCreatedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaConsumerService {

    private final AssignmentService assignmentService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "complaint-created-topic",
            groupId = "assignment-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeComplaintCreatedEvent(String message) {
        try {
            log.info("Received message: {}", message);
            ComplaintCreatedEvent event = objectMapper.readValue(message, ComplaintCreatedEvent.class);
            
            log.info("Processing complaint created event: Complaint ID: {}, Category: {}",
                    event.getComplaintId(), event.getCategory());

            assignmentService.autoAssignComplaint(event);

            log.info("Complaint auto-assigned successfully: {}", event.getComplaintId());
        } catch (Exception ex) {
            log.error("Error consuming complaint created event: {}", ex.getMessage(), ex);
        }
    }
}
