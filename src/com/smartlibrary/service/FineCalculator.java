package com.smartlibrary.service;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import com.smartlibrary.model.Loan;

/**
 * Service to calculate late return fines.
 * Formula: days late × RM 0.50
 * 
 * Assigned to: Izhan (Borrow/Return + Fines)
 */
public class FineCalculator {
    // Methods to define:
    // public double calculateFine(LocalDate dueDate, LocalDate returnDate);
    // public long calculateDaysLate(LocalDate dueDate, LocalDate returnDate);

    public static final double FINE_RATE_PER_DAY = 0.50;

    /**
     * Calculates the fine based on the due date and return date.
     * 
     * @param dueDate The due date of the loan.
     * @param returnDate The actual return date of the loan.
     * @return The calculated fine amount. Returns 0 if returned on or before the due date.
     */

    // Calculates the number of days late based on the due date and return date.
    public static long calculateDaysLate(Loan loan, LocalDate returnDate) {
        long daysLate = ChronoUnit.DAYS.between(loan.getDateLoanEnd(), returnDate);
        if (daysLate < 0) {
            return 0; // No late days if returned on or before the due date
        }
        return daysLate;
    }

    // Calculates the fine based on the loan's due date and the actual return date.
    public static double calculateFine(Loan loan, LocalDate returnDate) {
        return calculateDaysLate(loan, returnDate) * FINE_RATE_PER_DAY;
    }

    // Calculates the current fine for a loan based on today's date.
    public static double calculateCurrentFine(Loan loan) {
        return calculateFine(loan, LocalDate.now());
    }


}

