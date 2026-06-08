package com.citizenfix.escalation_service.exception;

public class EscalationNotFoundException extends RuntimeException {
    public EscalationNotFoundException(String message) {
        super(message);
    }

    public static EscalationNotFoundException withId(Long id) {
        return new EscalationNotFoundException("Escalation not found with ID: " + id);
    }

    public static EscalationNotFoundException forComplaint(Long complaintId) {
        return new EscalationNotFoundException("Escalation not found for complaint ID: " + complaintId);
    }
}
