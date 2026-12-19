package com.smartlibrary.view.loan;

import java.time.format.DateTimeFormatter;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import com.smartlibrary.model.Loan;

/**
 * Table row for the Borrow & Return screen: one loan joined with the
 * member name and book title for display.
 */
public class LoanRow {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final Loan loan;
    private final StringProperty loanId = new SimpleStringProperty();
    private final StringProperty memberName = new SimpleStringProperty();
    private final StringProperty bookTitle = new SimpleStringProperty();
    private final StringProperty borrowDate = new SimpleStringProperty();
    private final StringProperty loanStart = new SimpleStringProperty();
    private final StringProperty dueDate = new SimpleStringProperty();
    private final StringProperty returnDate = new SimpleStringProperty();
    private final StringProperty status = new SimpleStringProperty();

    public LoanRow(Loan loan, String memberName, String bookTitle) {
        this.loan = loan;
        this.loanId.set(loan.getLoanId());
        this.memberName.set(memberName);
        this.bookTitle.set(bookTitle);
        this.borrowDate.set(loan.getDateCreated() == null ? "—" : DATE.format(loan.getDateCreated()));
        this.loanStart.set(loan.getDateLoanStart() == null ? "—" : DATE.format(loan.getDateLoanStart()));
        this.dueDate.set(loan.getDateLoanEnd() == null ? "—" : DATE.format(loan.getDateLoanEnd()));
        this.returnDate.set(loan.getDateReturned() == null ? "—" : DATE.format(loan.getDateReturned()));
        this.status.set(prettyStatus(loan.getStatus().name()));
    }

    private static String prettyStatus(String status) {
        return status.charAt(0) + status.substring(1).toLowerCase();
    }

    public Loan getLoan() { return loan; }
    public String getLoanId() { return loanId.get(); }
    public String getMemberName() { return memberName.get(); }
    public String getBookTitle() { return bookTitle.get(); }
    public String getBorrowDate() { return borrowDate.get(); }
    public String getLoanStart() { return loanStart.get(); }
    public String getDueDate() { return dueDate.get(); }
    public String getReturnDate() { return returnDate.get(); }
    public String getStatus() { return status.get(); }

    public StringProperty loanIdProperty() { return loanId; }
    public StringProperty memberNameProperty() { return memberName; }
    public StringProperty bookTitleProperty() { return bookTitle; }
    public StringProperty borrowDateProperty() { return borrowDate; }
    public StringProperty loanStartProperty() { return loanStart; }
    public StringProperty dueDateProperty() { return dueDate; }
    public StringProperty returnDateProperty() { return returnDate; }
    public StringProperty statusProperty() { return status; }
}
