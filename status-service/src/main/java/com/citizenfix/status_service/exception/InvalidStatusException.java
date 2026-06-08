package com.citizenfix.status_service.exception;

public class InvalidStatusException extends RuntimeException {
    public InvalidStatusException(String message) {
        super(message);
    }
    public static InvalidStatusException invalidTransition(String from, String to) {
        return new InvalidStatusException(
                "Cannot transition from " + from + " to " + to
        );
    }

    public static InvalidStatusException invalidStatus(String status) {
        return new InvalidStatusException("Invalid status: " + status);
    }
}
