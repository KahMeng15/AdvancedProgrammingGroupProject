package com.smartlibrary.model;

import java.time.LocalDate;

/**
 * Model representing an alert / notification for overdue loans.
 * 
 * Attributes to include:
 * - notificationId
 * - userId
 * - loanId
 * - message
 * - notificationDate
 * - isRead
 * 
 * Assigned to: Qaiyyum (Threading + Observer)
 */
public class Notification {
    // Attributes to include: notificationId, userId, message, createdAt, isRead
    private final String notificationId;
    private final String userId;
    private final String loanId;
    private final String message;
    private final LocalDate notificationDate;
    private final boolean read;

    public Notification(String notificationId, String userId, String loanId, String message,
                        LocalDate notificationDate, boolean read) {
        this.notificationId = required(notificationId, "Notification ID");
        this.userId = required(userId, "User ID");
        this.loanId = loanId == null ? "" : loanId.trim();
        this.message = required(message, "Message");
        this.notificationDate = notificationDate;
        this.read = read;
    }

    private static String required(String value, String field) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(field + " is required.");
        return result;
    }

    public String getNotificationId() { return notificationId; }
    public String getUserId() { return userId; }
    public String getLoanId() { return loanId; }
    public String getMessage() { return message; }
    public LocalDate getNotificationDate() { return notificationDate; }
    public boolean isRead() { return read; }
}
