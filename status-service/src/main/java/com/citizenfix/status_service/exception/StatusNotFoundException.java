package com.citizenfix.status_service.exception;

public class StatusNotFoundException  extends RuntimeException{
    public StatusNotFoundException(String message) {
        super(message);
    }

    public static StatusNotFoundException forComplaint(Long complaintId) {
        return new StatusNotFoundException("Status not found for complaint " + complaintId);
    }

    public static StatusNotFoundException withId(Long id) {
        return new StatusNotFoundException("Status with ID " + id + " not found");
    }
}
