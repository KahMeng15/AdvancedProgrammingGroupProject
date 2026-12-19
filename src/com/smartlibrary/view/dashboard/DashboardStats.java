package com.smartlibrary.view.dashboard;

import com.smartlibrary.dao.BookDAO;
import com.smartlibrary.dao.LoanDAO;
import com.smartlibrary.dao.MemberDAO;
import com.smartlibrary.model.Loan;
import com.smartlibrary.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Assembles dashboard numbers with COUNT queries and one JOIN query for
 * the recent-activity list, keeping network round trips to a minimum.
 */
public class DashboardStats {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    public final int totalBooks;
    public final int activeLoans;
    public final int overdueLoans;
    public final int members;
    public final double unpaidFine;
    public final List<LoanActivityRow> activity;

    private DashboardStats(int totalBooks, int activeLoans, int overdueLoans,
                           int members, double unpaidFine, List<LoanActivityRow> activity) {
        this.totalBooks = totalBooks;
        this.activeLoans = activeLoans;
        this.overdueLoans = overdueLoans;
        this.members = members;
        this.unpaidFine = unpaidFine;
        this.activity = activity;
    }

    public static DashboardStats loadLibrarianStats() {
        try {
            int totalBooks = new BookDAO().countAll();
            int active = new LoanDAO().countTotalActiveLoans();
            int overdue = new LoanDAO().countTotalOverdueLoans();
            int memberCount = new MemberDAO().countAll();
            List<LoanActivityRow> activity = loadRecentActivity(null);
            return new DashboardStats(totalBooks, active, overdue, memberCount, 0, activity);
        } catch (Exception e) {
            return null;
        }
    }

    public static DashboardStats loadMemberStats(String userId) {
        try {
            LoanDAO loans = new LoanDAO();
            List<Loan> mine = loans.findByUserId(userId);
            int active = 0;
            int dueSoon = 0;
            for (Loan loan : mine) {
                if (loan.getStatus() == com.smartlibrary.model.enums.LoanStatus.ACTIVE
                        || loan.getStatus() == com.smartlibrary.model.enums.LoanStatus.OVERDUE) {
                    active++;
                }
                if (loan.getStatus() == com.smartlibrary.model.enums.LoanStatus.ACTIVE
                        && loan.getDateLoanEnd() != null
                        && !loan.getDateLoanEnd().isBefore(LocalDate.now())) {
                    dueSoon++;
                }
            }
            double unpaid = 0.0;
            for (com.smartlibrary.service.FineService.FineRecord record
                    : new com.smartlibrary.service.FineService().findFineRecords(userId, false)) {
                if (!record.isSettled()) {
                    unpaid += Math.max(record.getFine() - record.getPaid(), 0);
                }
            }
            List<LoanActivityRow> current = loadCurrentLoans(userId);
            return new DashboardStats(0, active, dueSoon, 0, unpaid, current);
        } catch (Exception e) {
            return null;
        }
    }

    // one join query instead of loading three tables into Java
    private static List<LoanActivityRow> loadRecentActivity(String userId) {
        String sql = "SELECT l.loan_id, l.status, l.date_created, u.name AS member_name, b.title AS book_title " +
                     "FROM LOANS l " +
                     "JOIN USERS u ON u.user_id = l.user_id " +
                     "JOIN BOOKS b ON b.asset_number = l.asset_number " +
                     (userId == null ? "" : "WHERE l.user_id = ? ") +
                     "ORDER BY l.date_created DESC FETCH FIRST 4 ROWS ONLY";
        List<LoanActivityRow> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (userId != null) {
                stmt.setString(1, userId);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(toRow(rs.getString("status"),
                            rs.getString("member_name"),
                            rs.getString("book_title"),
                            rs.getDate("date_created")));
                }
            }
        } catch (Exception e) {
            System.err.println("[DashboardStats] recent activity error: " + e.getMessage());
        }
        return rows;
    }

    private static List<LoanActivityRow> loadCurrentLoans(String userId) {
        String sql = "SELECT l.status, l.date_loan_end, b.title AS book_title " +
                     "FROM LOANS l " +
                     "JOIN BOOKS b ON b.asset_number = l.asset_number " +
                     "WHERE l.user_id = ? AND l.status IN ('ACTIVE', 'OVERDUE') " +
                     "ORDER BY l.date_loan_end ASC";
        List<LoanActivityRow> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    java.sql.Date due = rs.getDate("date_loan_end");
                    rows.add(new LoanActivityRow(
                            rs.getString("book_title"),
                            due == null ? "—" : due.toLocalDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
                            "",
                            "OVERDUE".equals(rs.getString("status")) ? "Overdue" : "Active"));
                }
            }
        } catch (Exception e) {
            System.err.println("[DashboardStats] current loans error: " + e.getMessage());
        }
        return rows;
    }

    static LoanActivityRow toRow(String status, String memberName, String bookTitle, java.sql.Date created) {
        String action;
        switch (status == null ? "ACTIVE" : status) {
            case "PENDING" -> action = "Borrow request";
            case "RETURNED" -> action = "Book returned";
            case "OVERDUE" -> action = "Loan overdue";
            default -> action = "Book borrowed";
        }
        String when = created == null ? "—" : DATE.format(created.toLocalDate().atStartOfDay());
        return new LoanActivityRow(action, memberName + " - " + bookTitle, when,
                "OVERDUE".equals(status) ? "Alert" : "Completed");
    }

    public static final class LoanActivityRow {
        private final String activity, subject, dateTime, status;

        public LoanActivityRow(String activity, String subject, String dateTime, String status) {
            this.activity = activity;
            this.subject = subject;
            this.dateTime = dateTime;
            this.status = status;
        }

        public String getActivity() { return activity; }
        public String getSubject() { return subject; }
        public String getDateTime() { return dateTime; }
        public String getStatus() { return status; }
    }
}
