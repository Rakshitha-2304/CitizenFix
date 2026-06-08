package com.citizenfix.insights_service.exception;

public class AnalyticsException extends RuntimeException {
    public AnalyticsException(String message) {
        super(message);
    }
    public AnalyticsException(String message, Throwable cause) {
        super(message, cause);
    }

    public static AnalyticsException reportGenerationFailed(String reason) {
        return new AnalyticsException("Report generation failed: " + reason);
    }

    public static AnalyticsException invalidDateRange() {
        return new AnalyticsException("Invalid date range provided");
    }
}
