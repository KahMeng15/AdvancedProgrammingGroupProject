package com.smartlibrary.model;

import java.time.LocalDate;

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

    public static final int LOAN_DURATION_DAYS = 14;
    
    private int loanId;
    private String assetNumber;
    private int userId;
    private int staffId;
    private LocalDate dateCreated;
    private LocalDate dateLoanStart;
    private LocalDate dateLoanEnd;
    private LocalDate dateReturned;
    private String transactionId;
    private LoanStatus status;

    // Constructor for creating a new loan
    public Loan(String assetNumber, int userId, int staffId, LocalDate dateCreated, LocalDate dateLoanStart, LocalDate dateLoanEnd, String transactionId, LoanStatus status) {
        this.assetNumber = assetNumber;
        this.userId = userId;
        this.staffId = staffId;
        this.dateCreated = dateCreated;
        this.dateLoanStart = dateLoanStart;
        this.dateLoanEnd = dateLoanStart.plusDays(LOAN_DURATION_DAYS); // Automatically set due date
        this.transactionId = transactionId;
        this.status = status;
    }
    //used when loading an existing loan from the database
    public Loan(int loanId, String assetNumber, int userId, int staffId, LocalDate dateCreated, LocalDate dateLoanStart, LocalDate dateLoanEnd, LocalDate dateReturned, String transactionId, LoanStatus status) {
        this.loanId = loanId;
        this.assetNumber = assetNumber;
        this.userId = userId;
        this.staffId = staffId;
        this.dateCreated = dateCreated;
        this.dateLoanStart = dateLoanStart;
        this.dateLoanEnd = dateLoanEnd;
        this.dateReturned = dateReturned;
        this.transactionId = transactionId;
        this.status = status;
    }

    public boolean isOverdue() {
        if (dateReturned != null) {
            return false; // Already returned
        }
        // Compare current date with dateLoanEnd to determine if overdue
        // This is a placeholder; actual implementation would require date parsing and comparison
        return false;
    }

    // Getters and Setters

    //loanId
    public int getLoanId() {
        return loanId;
    }
    public void setLoanId(int loanId) {
        this.loanId = loanId;
    }

    //assetNumber
    public String getAssetNumber() {
        return assetNumber;
    }
    public void setAssetNumber(String assetNumber) {
        this.assetNumber = assetNumber;
    }

    //userId
    public int getUserId() {
        return userId;
    }
    public void setUserId(int userId) {
        this.userId = userId;
    }

    //staffId
    public int getStaffId() {
        return staffId;
    }
    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }

    //dateCreated
    public LocalDate getDateCreated() {
        return dateCreated;
    }
    public void setDateCreated(LocalDate dateCreated) {
        this.dateCreated = dateCreated;
    }

    //dateLoanStart
    public LocalDate getDateLoanStart() {
        return dateLoanStart;
    }
    public void setDateLoanStart(LocalDate dateLoanStart) {
        this.dateLoanStart = dateLoanStart;
    }

    //dateLoanEnd
    public LocalDate getDateLoanEnd() {
        return dateLoanEnd;
    }
    public void setDateLoanEnd(LocalDate dateLoanEnd) {
        this.dateLoanEnd = dateLoanEnd;
    }

    //dateReturned
    public LocalDate getDateReturned() {
        return dateReturned;
    }
    public void setDateReturned(LocalDate dateReturned) {
        this.dateReturned = dateReturned;
    }

    //transactionId
    public String getTransactionId() {
        return transactionId;
    }
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    //status
    public LoanStatus getStatus() {
        return status;
    }
    public void setStatus(LoanStatus status) {
        this.status = status;
    }

    //are these complete? I think we need to add a method to calculate fines based on overdue days, and maybe a method to mark the loan as returned.
    //those will be implemented in the service layer, as they involve business logic and interactions with other components (like fines calculation and updating the loan status). The model should primarily represent the data structure.
}
