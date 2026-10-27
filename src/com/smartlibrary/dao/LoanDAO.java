package com.smartlibrary.dao;

import com.smartlibrary.model.Loan;

/**
 * Data Access Object for LOANS table operations via JDBC.
 * 
 * Operations to implement:
 * - Create new loan record
 * - Process return and update return date/status
 * - Query active loans by user
 * - Query overdue loans (loans where returnDate IS NULL and dueDate < CURRENT_DATE)
 * - Count total active and overdue loans
 * 
 * Assigned to: KM (Database Lead)
 */
public class LoanDAO implements BaseDAO<Loan, String> {
    // Loan DAO implementation
}

