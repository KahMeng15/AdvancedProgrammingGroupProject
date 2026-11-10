package com.smartlibrary.dao;

import com.smartlibrary.model.Transaction;
import com.smartlibrary.model.enums.PaymentMethod;
import com.smartlibrary.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for fine payment transactions via JDBC.
 * 
 * Operations implemented:
 * - Record new payment transaction
 * - Query transactions by loan or user
 * - Calculate total fines collected
 * 
 * Assigned to: KM (Database Lead)
 */

public class TransactionDAO implements BaseDAO<Transaction, String> {

    // Helper: Map ResultSet row to Transaction
    private Transaction mapRow(ResultSet rs) throws SQLException {
        Date payDate = rs.getDate("payment_date");
        String methodStr = rs.getString("payment_method");

        return new Transaction(
            rs.getString("transaction_id"),
            rs.getString("loan_id"),
            rs.getDouble("amount"),
            payDate != null ? payDate.toLocalDate() : null,
            methodStr != null ? PaymentMethod.valueOf(methodStr) : PaymentMethod.CASH
        );
    }

    @Override
    public boolean insert(Transaction tx) {
        String sql = "INSERT INTO TRANSACTIONS (transaction_id, loan_id, amount, payment_date, payment_method) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, tx.getTransactionId());
            stmt.setString(2, tx.getLoanId());
            stmt.setDouble(3, tx.getAmount());
            stmt.setDate(4, tx.getPaymentDate() != null ? Date.valueOf(tx.getPaymentDate()) : new Date(System.currentTimeMillis()));
            stmt.setString(5, tx.getPaymentMethod() != null ? tx.getPaymentMethod().name() : PaymentMethod.CASH.name());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] Insert error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Transaction tx) {
        String sql = "UPDATE TRANSACTIONS SET loan_id = ?, amount = ?, payment_date = ?, payment_method = ? " +
                     "WHERE transaction_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, tx.getLoanId());
            stmt.setDouble(2, tx.getAmount());
            stmt.setDate(3, tx.getPaymentDate() != null ? Date.valueOf(tx.getPaymentDate()) : null);
            stmt.setString(4, tx.getPaymentMethod() != null ? tx.getPaymentMethod().name() : PaymentMethod.CASH.name());
            stmt.setString(5, tx.getTransactionId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] Update error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(String transactionId) {
        String sql = "DELETE FROM TRANSACTIONS WHERE transaction_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, transactionId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] Delete error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Optional<Transaction> findById(String transactionId) {
        String sql = "SELECT * FROM TRANSACTIONS WHERE transaction_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, transactionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] findById error: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<Transaction> findAll() {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM TRANSACTIONS ORDER BY payment_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] findAll error: " + e.getMessage());
        }
        return list;
    }

    // --- Specialized Queries ---

    /**
     * Query all fine payments recorded for a specific loan.
     */
    public List<Transaction> findByLoanId(String loanId) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM TRANSACTIONS WHERE loan_id = ? ORDER BY payment_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, loanId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] findByLoanId error: " + e.getMessage());
        }
        return list;
    }

    /**
     * Query all fine payments made by a specific user (via JOIN on LOANS).
     */
    public List<Transaction> findByUserId(String userId) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.* FROM TRANSACTIONS t " +
                     "JOIN LOANS l ON t.loan_id = l.loan_id " +
                     "WHERE l.user_id = ? ORDER BY t.payment_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] findByUserId error: " + e.getMessage());
        }
        return list;
    }

    /**
     * Total amount of fines collected across all transactions.
     */
    public double getTotalFinesCollected() {
        String sql = "SELECT NVL(SUM(amount), 0) FROM TRANSACTIONS";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] getTotalFinesCollected error: " + e.getMessage());
        }
        return 0.0;
    }

    /**
     * Standalone main test runner.
     */
    public static void main(String[] args) {
        TransactionDAO txDAO = new TransactionDAO();

        System.out.println("=== 1. Testing Total Fines Collected ===");
        System.out.printf("Total Fines Collected: RM %.2f%n", txDAO.getTotalFinesCollected());

        System.out.println("\n=== 2. Testing findAll() ===");
        List<Transaction> list = txDAO.findAll();
        System.out.println("Total transactions found: " + list.size());

        DatabaseConnection.closeConnection();
    }
}
