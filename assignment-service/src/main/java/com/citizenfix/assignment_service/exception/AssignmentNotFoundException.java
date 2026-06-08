package com.citizenfix.assignment_service.exception;

public class AssignmentNotFoundException extends RuntimeException {
    public AssignmentNotFoundException(String message) {
        super(message);
    }

    public static AssignmentNotFoundException withId(Long id) {
        return new AssignmentNotFoundException("Assignment not found with ID: " + id);
    }

    public static AssignmentNotFoundException forComplaint(Long complaintId) {
        return new AssignmentNotFoundException("No assignment found for complaint ID: " + complaintId);
    }
}
