package com.citizenfix.assignment_service.exception;

public class NoAvailableOfficialException extends RuntimeException {
    public NoAvailableOfficialException(String message) {
        super(message);
    }

    public static NoAvailableOfficialException forCategory(String category) {
        return new NoAvailableOfficialException("No officials available for category: " + category);
    }
}
