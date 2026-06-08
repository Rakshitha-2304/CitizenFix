package com.citizenfix.complaint_service.service;


import com.citizenfix.complaint_service.events.ComplaintCreatedEvent;
import com.citizenfix.complaint_service.events.ComplaintStatusUpdatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String COMPLAINT_CREATED_TOPIC = "complaint-created-topic";
    private static final String COMPLAINT_STATUS_UPDATED_TOPIC = "complaint-status-updated-topic";

    public void publishComplaintCreatedEvent(ComplaintCreatedEvent event) {
        try {
            log.info("Publishing complaint created event for complaint ID: {}", event.getComplaintId());

            Message<ComplaintCreatedEvent> message = MessageBuilder
                    .withPayload(event)
                    .setHeader(KafkaHeaders.TOPIC, COMPLAINT_CREATED_TOPIC)
                    .setHeader(KafkaHeaders.KEY, event.getComplaintId().toString())
                    .build();

            kafkaTemplate.send(message);

            log.info("Complaint created event published successfully for complaint ID: {}", event.getComplaintId());
        } catch (Exception ex) {
            log.error("Error publishing complaint created event: {}", ex.getMessage(), ex);
            throw new RuntimeException("Failed to publish complaint created event", ex);
        }
    }
    public void publishComplaintStatusUpdatedEvent(ComplaintStatusUpdatedEvent event) {
        try {
            log.info("Publishing complaint status updated event for complaint ID: {}", event.getComplaintId());

            Message<ComplaintStatusUpdatedEvent> message = MessageBuilder
                    .withPayload(event)
                    .setHeader(KafkaHeaders.TOPIC, COMPLAINT_STATUS_UPDATED_TOPIC)
                    .setHeader(KafkaHeaders.KEY, event.getComplaintId().toString())
                    .build();

            kafkaTemplate.send(message);

            log.info("Complaint status updated event published successfully for complaint ID: {}", event.getComplaintId());
        } catch (Exception ex) {
            log.error("Error publishing complaint status updated event: {}", ex.getMessage(), ex);
            throw new RuntimeException("Failed to publish complaint status updated event", ex);
        }
    }
}