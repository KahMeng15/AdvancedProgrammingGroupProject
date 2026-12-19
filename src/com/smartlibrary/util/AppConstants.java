package com.smartlibrary.util;

import javafx.util.Duration;

/**
 * Global Constants for Library Business Rules:
 * - Fine Rate per day (RM 0.50)
 * - Standard Loan Duration (14 days)
 * - Loan limits (Student: 3, Staff: 5)
 * - Overdue checker background interval (e.g., every 6 hours)
 */
public final class AppConstants {
    private AppConstants() {} // Prevent instantiation

    public static final double FINE_RATE_PER_DAY = 0.50;
    public static final int STANDARD_LOAN_DURATION_DAYS = 14;
    public static final int STUDENT_LOAN_LIMIT = 3;
    public static final int STAFF_LOAN_LIMIT = 5;
    public static final long OVERDUE_CHECK_INTERVAL_HOURS = 6;
}
