package com.smartlibrary.model;

import com.smartlibrary.model.enums.LoanStatus;

/**
 * Model representing a book borrowing record.
 * 
 * Attributes to include:
 * - loanId
 * - assetNumber (FK to Books)
 * - userId (FK to Members)
 * - staffId (FK to Librarian who issued)
 * - dateCreated
 * - dateLoanStart
 * - dateLoanEnd (Due date: 14 days)
 * - dateReturned
 * - transactionId
 * - status (LoanStatus)
 * 
 * Assigned to: Izhan (Borrow/Return + Fines)
 */
public class Loan {
    // Loan definition
}

