package org.groomi.groomidevbackend.notifications.enums;

public enum NotificationType {
    NEW_APPOINTMENT,
    UPDATE_APPOINTMENT,
    CANCEL_APPOINTMENT,
    APPOINTMENT_REMINDER,
    APPOINTMENT_COMPLETED,

    // Assignments
    NEW_ASSIGNMENT,
    ASSIGNMENT_ACCEPTED,
    ASSIGNMENT_DECLINED,
    ASSIGNMENT_REMOVED,

    // Business
    WELCOME,
    EMPLOYEE_ADDED,
    EMPLOYEE_REMOVED,
    ROLE_UPDATED,
    BUSINESS_UPDATE,

    // System
    ACCOUNT_SECURITY,
    SYSTEM_UPDATE
}
