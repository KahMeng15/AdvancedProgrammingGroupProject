package com.smartlibrary.service;

import com.smartlibrary.util.AppConstants;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Late fine calculation: days late x RM0.50 per day.
 */
public class FineCalculator {

    public long calculateDaysLate(LocalDate dueDate, LocalDate returnDate) {
        if (dueDate == null) {
            return 0;
        }
        LocalDate effective = returnDate == null ? LocalDate.now() : returnDate;
        long days = ChronoUnit.DAYS.between(dueDate, effective);
        return Math.max(days, 0);
    }

    public double calculateFine(LocalDate dueDate, LocalDate returnDate) {
        return calculateDaysLate(dueDate, returnDate) * AppConstants.FINE_RATE_PER_DAY;
    }
}
