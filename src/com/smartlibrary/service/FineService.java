package com.smartlibrary.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.smartlibrary.dao.LoanDAO;
import com.smartlibrary.dao.TransactionDAO;
import com.smartlibrary.model.Loan;
import com.smartlibrary.model.enums.LoanStatus;
import com.smartlibrary.model.enums.PaymentMethod;

/**
 * Builds fine records from loans: any loan past its due date (or already
 * returned late) owes days late x RM0.50. A recorded payment in
 * TRANSACTIONS marks the fine as paid.
 */
public class FineService {

    private final LoanDAO loanDAO = new LoanDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final FineCalculator calculator = new FineCalculator();

    public List<FineRecord> findFineRecords(String userId, boolean librarianView) {
        String sql = "SELECT l.loan_id, l.user_id, l.asset_number, l.status, " +
                     "l.date_loan_end, l.date_returned, " +
                     "u.name AS member_name, b.title AS book_title, " +
                     "NVL(SUM(t.amount), 0) AS paid " +
                     "FROM LOANS l " +
                     "JOIN USERS u ON u.user_id = l.user_id " +
                     "JOIN BOOKS b ON b.asset_number = l.asset_number " +
                     "LEFT JOIN TRANSACTIONS t ON t.loan_id = l.loan_id " +
                     (librarianView ? "" : "WHERE l.user_id = ? ") +
                     "GROUP BY l.loan_id, l.user_id, l.asset_number, l.status, " +
                     "l.date_loan_end, l.date_returned, u.name, b.title";
        List<FineRecord> records = new ArrayList<>();
        try (java.sql.Connection conn = com.smartlibrary.util.DatabaseConnection.getConnection();
             java.sql.PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (!librarianView) {
                stmt.setString(1, userId);
            }
            try (java.sql.ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Loan loan = new Loan(rs.getString("loan_id"),
                            rs.getString("asset_number"), rs.getString("user_id"),
                            null, null, null,
                            toDate(rs.getDate("date_loan_end")),
                            toDate(rs.getDate("date_returned")),
                            LoanStatus.valueOf(rs.getString("status")));
                    if (!isFineRelevant(loan)) {
                        continue;
                    }
                    double fine = calculator.calculateFine(loan.getDateLoanEnd(),
                            loan.getStatus() == LoanStatus.RETURNED ? loan.getDateReturned() : null);
                    if (fine <= 0) {
                        continue;
                    }
                    double paid = rs.getDouble("paid");
                    records.add(new FineRecord(
                            loan.getLoanId(),
                            loan.getUserId(),
                            loan.getAssetNumber(),
                            rs.getString("member_name"),
                            rs.getString("book_title"),
                            calculator.calculateDaysLate(loan.getDateLoanEnd(),
                                    loan.getStatus() == LoanStatus.RETURNED ? loan.getDateReturned() : null),
                            fine,
                            paid,
                            paid >= fine));
                }
            }
        } catch (Exception e) {
            System.err.println("[FineService] findFineRecords error: " + e.getMessage());
        }
        return records;
    }

    private static java.time.LocalDate toDate(java.sql.Date date) {
        return date == null ? null : date.toLocalDate();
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
        PaymentMethod paymentMethod =
                PaymentMethod.valueOf(method);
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
        private final String loanId, userId, assetNumber, memberName, bookTitle;
        private final long daysLate;
        private final double fine, paid;

        public FineRecord(String loanId, String userId, String assetNumber, String memberName,
                          String bookTitle, long daysLate, double fine, double paid, boolean settled) {
            this.loanId = loanId;
            this.userId = userId;
            this.assetNumber = assetNumber;
            this.memberName = memberName;
            this.bookTitle = bookTitle;
            this.daysLate = daysLate;
            this.fine = fine;
            this.paid = paid;
            this.settled = settled;
        }

        public String getLoanId() { return loanId; }
        public String getUserId() { return userId; }
        public String getAssetNumber() { return assetNumber; }
        public String getMemberName() { return memberName; }
        public String getBookTitle() { return bookTitle; }
        public long getDaysLate() { return daysLate; }
        public double getFine() { return fine; }
        public double getPaid() { return paid; }
        private final boolean settled;
        public boolean isSettled() { return settled; }
    }
}
