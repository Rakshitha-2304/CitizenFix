package com.citizenfix.assignment_service.exception;

public class InvalidAssignmentException extends RuntimeException {
    public InvalidAssignmentException(String message) {
        super(message);
    }

    public static InvalidAssignmentException alreadyAssigned(Long complaintId) {
        return new InvalidAssignmentException("Complaint already assigned: " + complaintId);
    }

    public static InvalidAssignmentException statusTransitionInvalid(String from, String to) {
        return new InvalidAssignmentException("Invalid status transition from " + from + " to " + to);
    }
}
