package com.smartlibrary.service;

import com.smartlibrary.dao.LoanDAO;
import com.smartlibrary.dao.TransactionDAO;
import com.smartlibrary.model.Loan;
import com.smartlibrary.model.enums.LoanStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds fine records from loans: any loan past its due date (or already
 * returned late) owes days late x RM0.50. A recorded payment in
 * TRANSACTIONS marks the fine as paid.
 */
public class FineService {

    private final LoanDAO loanDAO = new LoanDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final FineCalculator calculator = new FineCalculator();

    public List<FineRecord> findFineRecords(String userId, boolean librarianOnly) {
        List<Loan> loans = new ArrayList<>();
        if (librarianOnly) {
            loans.addAll(loanDAO.findOverdueLoans());
        } else {
            for (Loan loan : loanDAO.findAll()) {
                if (!loan.getUserId().equals(userId)) {
                    continue;
                }
                if (isFineRelevant(loan)) {
                    loans.add(loan);
                }
            }
        }

        Map<String, Double> paidByLoan = new HashMap<>();
        for (Loan loan : loans) {
            double paid = 0.0;
            for (com.smartlibrary.model.Transaction tx : transactionDAO.findByLoanId(loan.getLoanId())) {
                paid += tx.getAmount();
            }
            if (paid > 0) {
                paidByLoan.put(loan.getLoanId(), paid);
            }
        }

        List<FineRecord> records = new ArrayList<>();
        for (Loan loan : loans) {
            double fine = calculator.calculateFine(loan.getDateLoanEnd(), null);
            if (loan.getStatus() == LoanStatus.RETURNED) {
                fine = calculator.calculateFine(loan.getDateLoanEnd(), loan.getDateReturned());
            }
            if (fine <= 0) {
                continue;
            }
            double paid = paidByLoan.getOrDefault(loan.getLoanId(), 0.0);
            records.add(new FineRecord(
                    loan.getLoanId(),
                    loan.getUserId(),
                    loan.getAssetNumber(),
                    calculator.calculateDaysLate(loan.getDateLoanEnd(),
                            loan.getStatus() == LoanStatus.RETURNED ? loan.getDateReturned() : null),
                    fine,
                    paid,
                    paid >= fine));
        }
        return records;
    }

    private boolean isFineRelevant(Loan loan) {
        if (loan.getStatus() == LoanStatus.PENDING) {
            return false;
        }
        if (loan.getDateLoanEnd() == null) {
            return false;
        }
        LocalDate reference = loan.getStatus() == LoanStatus.RETURNED
                ? loan.getDateReturned() : LocalDate.now();
        return reference.isAfter(loan.getDateLoanEnd());
    }

    public boolean recordPayment(String loanId, double amount, String method) {
        String nextId = nextTransactionId();
        com.smartlibrary.model.enums.PaymentMethod paymentMethod =
                com.smartlibrary.model.enums.PaymentMethod.valueOf(method);
        return transactionDAO.insert(new com.smartlibrary.model.Transaction(
                nextId, loanId, amount, LocalDate.now(), paymentMethod));
    }

    private String nextTransactionId() {
        int highest = 0;
        for (com.smartlibrary.model.Transaction tx : transactionDAO.findAll()) {
            String id = tx.getTransactionId();
            if (id.startsWith("T-")) {
                try {
                    int number = Integer.parseInt(id.substring(2));
                    if (number > highest) {
                        highest = number;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("T-%04d", highest + 1);
    }

    public static final class FineRecord {
        private final String loanId, userId, assetNumber;
        private final long daysLate;
        private final double fine, paid;

        public FineRecord(String loanId, String userId, String assetNumber,
                          long daysLate, double fine, double paid, boolean settled) {
            this.loanId = loanId;
            this.userId = userId;
            this.assetNumber = assetNumber;
            this.daysLate = daysLate;
            this.fine = fine;
            this.paid = paid;
            this.settled = settled;
        }

        public String getLoanId() { return loanId; }
        public String getUserId() { return userId; }
        public String getAssetNumber() { return assetNumber; }
        public long getDaysLate() { return daysLate; }
        public double getFine() { return fine; }
        public double getPaid() { return paid; }
        private final boolean settled;
        public boolean isSettled() { return settled; }
    }
}
