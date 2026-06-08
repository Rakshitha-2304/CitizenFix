package com.citizenfix.status_service.enums;

public enum StatusChangeReason {
    AUTO_ASSIGNED,
    MANUAL_ASSIGNED,
    OFFICIAL_ACCEPTED,
    OFFICIAL_REJECTED,
    OFFICIAL_STARTED,
    OFFICIAL_COMPLETED,
    ADMIN_ESCALATED,
    ADMIN_CLOSED,
    CITIZEN_CANCELLED,
    SYSTEM_TIMEOUT,
    OTHER
}
