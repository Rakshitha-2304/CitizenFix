package com.citizenfix.escalation_service.exception;

public class InvalidEscalationException extends RuntimeException {
    public InvalidEscalationException(String message) {
        super(message);
    }

    public static InvalidEscalationException alreadyEscalated(Long complaintId) {
        return new InvalidEscalationException("Complaint already escalated with ID: " + complaintId);
    }
}
