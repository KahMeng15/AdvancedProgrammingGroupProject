package com.smartlibrary.service;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import com.smartlibrary.dao.BookDAO;
import com.smartlibrary.dao.LoanDAO;
import com.smartlibrary.dao.TransactionDAO;
import com.smartlibrary.model.*;
import com.smartlibrary.model.enums.PaymentMethod;


/**
 * Service managing borrowing and return business rules:
 * - Check member loan limit (Student: 3, Staff: 5)
 * - Check member overdue status / existing unpaid fines before issuing
 * - Default 14 days loan duration
 * - Update book status (AVAILABLE / BORROWED) on borrow and return
 * 
 * Assigned to: Izhan (Borrow/Return + Fines)
 */

//                       MATCH MEMBER AND BOOK METHOD

public class LoanService {
    // Service business methods

    private final LoanDAO loanDAO;
    private final BookDAO bookDAO;
    private final TransactionDAO transactionDAO;

    public LoanService(LoanDAO loanDAO, BookDAO bookDAO, TransactionDAO transactionDAO) {
        this.loanDAO = loanDAO;
        this.bookDAO = bookDAO;
        this.transactionDAO = transactionDAO;
    }

    //borrow

    public Loan borrowBook(Member member, Book book, String staffId) throws LoanException, SQLException
    {
        // rule 1: book must be on the shelf
        if(!"AVAILABLE".equals(book.getStatus()))
            throw new LoanException("This book is not available");
        List<Loan> activeLoans = loanDAO.findActiveLoansByUserId(member.getUserId); //method for the member class

        //rule 2: loan limit (Student:3,Staff:5), user will have to put it
        if(activeLoans.size()>= member.getLoanLimit())
            throw new LoanException("Loan limit reached (" +member.getLoanLimit() + ")");

        //rule 3: no overdue books allowed
        for (Loan active: activeLoans)
        {
            if (active.isOverdue())
            {
                double fine = FineCalculator.calculateCurrentFine(active);
                throw new LoanException("Member has an overdue book (fine so far: RM" + String.format("%.2f", fine) + "). Return and pay the fine first.");
            }
        }

        //when all checks passed: create loan (due date = today + 14days, set in Loan)
        Loan loan = new Loan(book.getAssetNumber(), member.getUserId, staffId);
        loanDAO.insert(loan);

        book.setStatus("BORROWED");
        bookDAO.update(book);
        
        return loan;

    }

    //return method, returns the receipt or null if there was no fine
    public Transaction returnBook(Loan loan, Book book, PaymentMethod method) throws LoanException,SQLException
    {
        if (loan.isReturned())
        {
            throw new LoanException("This book has already been returned");
        }

        LocalDate today = LocalDate.now();
        double fine = FineCalculator.calculateFine(loan, today);

        //validate before changing anything
        if(fine > 0 && method == null)
        {
            throw new LoanException("Please choose a payment method for the fine of RM" + String.format("%.2f",fine) + ".");
        }

        Transaction receipt = null;
        if (fine > 0)
        {
            receipt = new Transaction(loan.getLoanId(), fine, method);
            transactionDAO.insert(receipt);
            loan.setTransactionId(receipt.getTransactionId());
        }

        loan.setDateReturned(today);
        loanDAO.update(loan);

        book.setStatus("AVAILABLE");
        bookDAO.update(book);

        return receipt;

    }

}

