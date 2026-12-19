package com.smartlibrary.service;

import com.smartlibrary.dao.BookDAO;
import com.smartlibrary.dao.LoanDAO;
import com.smartlibrary.model.Book;
import com.smartlibrary.model.Loan;
import com.smartlibrary.model.Member;
import com.smartlibrary.model.enums.BookStatus;
import com.smartlibrary.model.enums.LoanStatus;
import com.smartlibrary.util.AppConstants;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Borrow and return business rules: loan limits, book availability,
 * 14-day loan period, request approve/reject.
 */
public class LoanService {
    private final LoanDAO loanDAO = new LoanDAO();
    private final BookDAO bookDAO = new BookDAO();

    public void requestBorrow(Member member, String assetNumber) throws LoanException {
        Book book = bookDAO.findById(assetNumber)
                .orElseThrow(() -> new LoanException("Book not found: " + assetNumber));

        if (book.getStatus() != BookStatus.AVAILABLE) {
            throw new LoanException("This copy is not available right now.");
        }

        int active = loanDAO.countActiveLoansByUser(member.getUserId());
        if (active >= member.getLoanLimit()) {
            throw new LoanException("Loan limit reached (" + member.getLoanLimit()
                    + " books). Return a book before borrowing again.");
        }

        Loan request = new Loan(
                nextLoanId(),
                assetNumber,
                member.getUserId(),
                member.getUserId(),
                LocalDate.now(),
                null,
                null,
                null,
                LoanStatus.PENDING);
        loanDAO.insert(request);
    }

    public void approveBorrow(String loanId, String librarianId) throws LoanException {
        Loan loan = getPendingLoan(loanId);

        if (!loanDAO.issueLoan(new Loan(
                loan.getLoanId(),
                loan.getAssetNumber(),
                loan.getUserId(),
                librarianId,
                LocalDate.now(),
                LocalDate.now(),
                LocalDate.now().plusDays(AppConstants.STANDARD_LOAN_DURATION_DAYS),
                null,
                LoanStatus.ACTIVE))) {
            throw new LoanException("Could not approve the loan — the book may no longer be available.");
        }
    }

    public void rejectBorrow(String loanId) throws LoanException {
        getPendingLoan(loanId);
        loanDAO.delete(loanId);
    }

    public void confirmReturn(String loanId, LocalDate returnDate) throws LoanException {
        Loan loan = loanDAO.findById(loanId)
                .orElseThrow(() -> new LoanException("Loan not found: " + loanId));
        if (loan.getStatus() == LoanStatus.PENDING) {
            throw new LoanException("This request has not been approved yet.");
        }
        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new LoanException("This loan has already been returned.");
        }
        if (!loanDAO.processReturn(loanId, returnDate)) {
            throw new LoanException("Return failed — please try again.");
        }
    }

    public List<Loan> findAllLoans() {
        return loanDAO.findAll();
    }

    public List<Loan> findLoansByUser(String userId) {
        List<Loan> result = new ArrayList<>();
        for (Loan loan : loanDAO.findAll()) {
            if (loan.getUserId().equals(userId)) {
                result.add(loan);
            }
        }
        return result;
    }

    private Loan getPendingLoan(String loanId) throws LoanException {
        Loan loan = loanDAO.findById(loanId)
                .orElseThrow(() -> new LoanException("Loan not found: " + loanId));
        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new LoanException("This request is no longer pending.");
        }
        return loan;
    }

    private String nextLoanId() {
        int highest = loanDAO.findMaxLoanNumber();
        return String.format("L-%04d", highest + 1);
    }
}
