package com.smartlibrary.model;

import com.smartlibrary.model.enums.LoanStatus;
import java.time.LocalDate;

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
    // Attributes to include: loanId, assetNumber, userId, staffId, dateCreated,
    // dateLoanStart, dateLoanEnd, dateReturned, transactionId, status
    private final String loanId;
    private final String assetNumber;
    private final String userId;
    private final String staffId;
    private final LocalDate dateCreated;
    private final LocalDate dateLoanStart;
    private final LocalDate dateLoanEnd;
    private final LocalDate dateReturned;
    private final LoanStatus status;

    public Loan(String loanId, String assetNumber, String userId, String staffId,
                LocalDate dateCreated, LocalDate dateLoanStart, LocalDate dateLoanEnd,
                LocalDate dateReturned, LoanStatus status) {
        this.loanId = required(loanId, "Loan ID");
        this.assetNumber = required(assetNumber, "Asset number");
        this.userId = required(userId, "User ID");
        this.staffId = staffId == null ? "" : staffId.trim();
        this.dateCreated = dateCreated;
        this.dateLoanStart = dateLoanStart;
        this.dateLoanEnd = dateLoanEnd;
        this.dateReturned = dateReturned;
        this.status = status == null ? LoanStatus.ACTIVE : status;
    }

    private static String required(String value, String field) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(field + " is required.");
        return result;
    }

    public String getLoanId() { return loanId; }
    public String getAssetNumber() { return assetNumber; }
    public String getUserId() { return userId; }
    public String getStaffId() { return staffId; }
    public LocalDate getDateCreated() { return dateCreated; }
    public LocalDate getDateLoanStart() { return dateLoanStart; }
    public LocalDate getDateLoanEnd() { return dateLoanEnd; }
    public LocalDate getDateReturned() { return dateReturned; }
    public LoanStatus getStatus() { return status; }
}
