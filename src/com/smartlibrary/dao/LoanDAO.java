package com.smartlibrary.dao;

import com.smartlibrary.model.Loan;
import com.smartlibrary.model.enums.BookStatus;
import com.smartlibrary.model.enums.LoanStatus;
import com.smartlibrary.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for LOANS table operations via JDBC.
 * 
 * Operations implemented:
 * - Create new loan record (with transactional book status update)
 * - Process return and update return date/status
 * - Query active loans by user
 * - Query overdue loans (where dateReturned IS NULL and dateLoanEnd < CURRENT_DATE)
 * - Count active loans per user and overall system metrics
 * 
 * Assigned to: KM (Database Lead)
 */

public class LoanDAO implements BaseDAO<Loan, String> {

    // Helper: Map a single ResultSet row into a Loan object
    private Loan mapRow(ResultSet rs) throws SQLException {
        Date createdDate = rs.getDate("date_created");
        Date startDate = rs.getDate("date_loan_start");
        Date endDate = rs.getDate("date_loan_end");
        Date returnedDate = rs.getDate("date_returned");
        String statusStr = rs.getString("status");

        return new Loan(
            rs.getString("loan_id"),
            rs.getString("asset_number"),
            rs.getString("user_id"),
            rs.getString("staff_id"),
            createdDate != null ? createdDate.toLocalDate() : null,
            startDate != null ? startDate.toLocalDate() : null,
            endDate != null ? endDate.toLocalDate() : null,
            returnedDate != null ? returnedDate.toLocalDate() : null,
            statusStr != null ? LoanStatus.valueOf(statusStr) : LoanStatus.ACTIVE
        );
    }

    @Override
    public boolean insert(Loan loan) {
        String sql = "INSERT INTO LOANS (loan_id, asset_number, user_id, staff_id, date_created, " +
                     "date_loan_start, date_loan_end, date_returned, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, loan.getLoanId());
            stmt.setString(2, loan.getAssetNumber());
            stmt.setString(3, loan.getUserId());
            stmt.setString(4, loan.getStaffId());
            stmt.setDate(5, loan.getDateCreated() != null ? Date.valueOf(loan.getDateCreated()) : new Date(System.currentTimeMillis()));
            stmt.setDate(6, loan.getDateLoanStart() != null ? Date.valueOf(loan.getDateLoanStart()) : new Date(System.currentTimeMillis()));
            stmt.setDate(7, loan.getDateLoanEnd() != null ? Date.valueOf(loan.getDateLoanEnd()) : null);
            stmt.setDate(8, loan.getDateReturned() != null ? Date.valueOf(loan.getDateReturned()) : null);
            stmt.setString(9, loan.getStatus() != null ? loan.getStatus().name() : LoanStatus.ACTIVE.name());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[LoanDAO] Insert error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Loan loan) {
        String sql = "UPDATE LOANS SET asset_number = ?, user_id = ?, staff_id = ?, " +
                     "date_loan_start = ?, date_loan_end = ?, date_returned = ?, status = ? " +
                     "WHERE loan_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, loan.getAssetNumber());
            stmt.setString(2, loan.getUserId());
            stmt.setString(3, loan.getStaffId());
            stmt.setDate(4, loan.getDateLoanStart() != null ? Date.valueOf(loan.getDateLoanStart()) : null);
            stmt.setDate(5, loan.getDateLoanEnd() != null ? Date.valueOf(loan.getDateLoanEnd()) : null);
            stmt.setDate(6, loan.getDateReturned() != null ? Date.valueOf(loan.getDateReturned()) : null);
            stmt.setString(7, loan.getStatus() != null ? loan.getStatus().name() : LoanStatus.ACTIVE.name());
            stmt.setString(8, loan.getLoanId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[LoanDAO] Update error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(String loanId) {
        String sql = "DELETE FROM LOANS WHERE loan_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, loanId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[LoanDAO] Delete error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Optional<Loan> findById(String loanId) {
        String sql = "SELECT * FROM LOANS WHERE loan_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, loanId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[LoanDAO] findById error: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<Loan> findAll() {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT * FROM LOANS ORDER BY date_created DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                loans.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("[LoanDAO] findAll error: " + e.getMessage());
        }
        return loans;
    }

    // --- Specialized Operations ---

    /**
     * Issues a new loan and atomically marks the book as BORROWED within a transaction.
     * If the loan row already exists (a PENDING request being approved), it is
     * updated instead of inserted.
     */
    public boolean issueLoan(Loan loan) {
        String updateLoanSql = "UPDATE LOANS SET staff_id = ?, date_created = ?, " +
                               "date_loan_start = ?, date_loan_end = ?, status = ? " +
                               "WHERE loan_id = ?";
        String insertLoanSql = "INSERT INTO LOANS (loan_id, asset_number, user_id, staff_id, date_created, " +
                               "date_loan_start, date_loan_end, status) " +
                               "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String updateBookSql = "UPDATE BOOKS SET status = ? WHERE asset_number = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Update the existing row (approve flow) or insert a new one
            try (PreparedStatement stmtLoan = conn.prepareStatement(updateLoanSql)) {
                stmtLoan.setString(1, loan.getStaffId());
                stmtLoan.setDate(2, loan.getDateCreated() != null ? Date.valueOf(loan.getDateCreated()) : new Date(System.currentTimeMillis()));
                stmtLoan.setDate(3, Date.valueOf(loan.getDateLoanStart()));
                stmtLoan.setDate(4, Date.valueOf(loan.getDateLoanEnd()));
                stmtLoan.setString(5, LoanStatus.ACTIVE.name());
                stmtLoan.setString(6, loan.getLoanId());
                int updated = stmtLoan.executeUpdate();
                if (updated == 0) {
                    try (PreparedStatement stmtInsert = conn.prepareStatement(insertLoanSql)) {
                        stmtInsert.setString(1, loan.getLoanId());
                        stmtInsert.setString(2, loan.getAssetNumber());
                        stmtInsert.setString(3, loan.getUserId());
                        stmtInsert.setString(4, loan.getStaffId());
                        stmtInsert.setDate(5, loan.getDateCreated() != null ? Date.valueOf(loan.getDateCreated()) : new Date(System.currentTimeMillis()));
                        stmtInsert.setDate(6, Date.valueOf(loan.getDateLoanStart()));
                        stmtInsert.setDate(7, Date.valueOf(loan.getDateLoanEnd()));
                        stmtInsert.setString(8, LoanStatus.ACTIVE.name());
                        stmtInsert.executeUpdate();
                    }
                }
            }

            // 2. Mark Book as BORROWED
            try (PreparedStatement stmtBook = conn.prepareStatement(updateBookSql)) {
                stmtBook.setString(1, BookStatus.BORROWED.name());
                stmtBook.setString(2, loan.getAssetNumber());
                stmtBook.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("[LoanDAO] issueLoan error, rolling back: " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ex) { ex.printStackTrace(); }
            }
        }
    }

    /**
     * Processes book return: sets date_returned, marks loan as RETURNED, and book as AVAILABLE.
     */
    public boolean processReturn(String loanId, LocalDate returnDate) {
        Optional<Loan> loanOpt = findById(loanId);
        if (loanOpt.isEmpty()) {
            System.err.println("[LoanDAO] processReturn failed: loan not found " + loanId);
            return false;
        }
        Loan loan = loanOpt.get();

        String updateLoanSql = "UPDATE LOANS SET date_returned = ?, status = ? WHERE loan_id = ?";
        String updateBookSql = "UPDATE BOOKS SET status = ? WHERE asset_number = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Begin transaction

            try (PreparedStatement stmtLoan = conn.prepareStatement(updateLoanSql)) {
                stmtLoan.setDate(1, Date.valueOf(returnDate));
                stmtLoan.setString(2, LoanStatus.RETURNED.name());
                stmtLoan.setString(3, loanId);
                stmtLoan.executeUpdate();
            }

            try (PreparedStatement stmtBook = conn.prepareStatement(updateBookSql)) {
                stmtBook.setString(1, BookStatus.AVAILABLE.name());
                stmtBook.setString(2, loan.getAssetNumber());
                stmtBook.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("[LoanDAO] processReturn error, rolling back: " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ex) { ex.printStackTrace(); }
            }
        }
    }

    /**
     * Query all active loans for a specific member.
     */
    public List<Loan> findActiveLoansByUserId(String userId) {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT * FROM LOANS WHERE user_id = ? AND status = 'ACTIVE' ORDER BY date_loan_end ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    loans.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[LoanDAO] findActiveLoansByUserId error: " + e.getMessage());
        }
        return loans;
    }

    /**
     * Query all overdue loans (either status is OVERDUE, or ACTIVE with due date in the past).
     */
    public List<Loan> findOverdueLoans() {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT * FROM LOANS WHERE status = 'OVERDUE' " +
                     "OR (status = 'ACTIVE' AND date_loan_end < TRUNC(SYSDATE)) " +
                     "ORDER BY date_loan_end ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                loans.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("[LoanDAO] findOverdueLoans error: " + e.getMessage());
        }
        return loans;
    }

    /**
     * Query all loans for a specific member, newest first.
     */
    public List<Loan> findByUserId(String userId) {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT * FROM LOANS WHERE user_id = ? ORDER BY date_created DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    loans.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[LoanDAO] findByUserId error: " + e.getMessage());
        }
        return loans;
    }

    /**
     * Counts active loans for a given user (used to enforce loan limits).
     */
    public int countActiveLoansByUser(String userId) {
        String sql = "SELECT COUNT(*) FROM LOANS WHERE user_id = ? AND status = 'ACTIVE'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("[LoanDAO] countActiveLoansByUser error: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Total active loans across the system (for dashboard metric cards).
     */
    public int countTotalActiveLoans() {
        String sql = "SELECT COUNT(*) FROM LOANS WHERE status = 'ACTIVE'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[LoanDAO] countTotalActiveLoans error: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Total overdue loans across the system (for dashboard metric cards).
     */
    public int countTotalOverdueLoans() {
        String sql = "SELECT COUNT(*) FROM LOANS WHERE status = 'OVERDUE' " +
                     "OR (status = 'ACTIVE' AND date_loan_end < TRUNC(SYSDATE))";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[LoanDAO] countTotalOverdueLoans error: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Batch updates loan status to 'OVERDUE' for any active loans whose due date has passed.
     * Designed to be called periodically by OverdueCheckerService.
     */
    public int updateOverdueStatuses() {
        String sql = "UPDATE LOANS SET status = 'OVERDUE' WHERE status = 'ACTIVE' AND date_loan_end < TRUNC(SYSDATE)";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            return stmt.executeUpdate(sql);
        } catch (SQLException e) {
            System.err.println("[LoanDAO] updateOverdueStatuses error: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Highest numeric loan number in use (rows are L-0001, L-0002, ...).
     * One lightweight query for generating the next loan ID.
     */
    public int findMaxLoanNumber() {
        String sql = "SELECT NVL(MAX(TO_NUMBER(SUBSTR(loan_id, 3))), 0) FROM LOANS WHERE loan_id LIKE 'L-%'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[LoanDAO] findMaxLoanNumber error: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Standalone main test runner.
     */
    public static void main(String[] args) {
        LoanDAO dao = new LoanDAO();

        System.out.println("=== 1. Testing Metrics ===");
        System.out.println("Active Loans: " + dao.countTotalActiveLoans());
        System.out.println("Overdue Loans: " + dao.countTotalOverdueLoans());

        System.out.println("\n=== 2. Testing issueLoan (Transactional) ===");
        Loan testLoan = new Loan(
            "TEST-LOAN-01",
            "B001",
            "U002",
            "U001",
            LocalDate.now(),
            LocalDate.now(),
            LocalDate.now().plusDays(14),
            null,
            LoanStatus.ACTIVE
        );

        boolean issued = dao.issueLoan(testLoan);
        System.out.println("Issued test loan: " + issued);
        System.out.println("Active loans for user U002: " + dao.countActiveLoansByUser("U002"));

        System.out.println("\n=== 3. Testing processReturn ===");
        boolean returned = dao.processReturn("TEST-LOAN-01", LocalDate.now());
        System.out.println("Returned test loan: " + returned);

        System.out.println("\n=== 4. Cleaning up test record ===");
        boolean deleted = dao.delete("TEST-LOAN-01");
        System.out.println("Deleted test loan: " + deleted);

        DatabaseConnection.closeConnection();
    }
}
