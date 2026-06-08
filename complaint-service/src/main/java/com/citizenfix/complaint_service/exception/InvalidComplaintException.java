package com.citizenfix.complaint_service.exception;

public class InvalidComplaintException extends RuntimeException {
    public InvalidComplaintException(String message) {
        super(message);
    }
}
