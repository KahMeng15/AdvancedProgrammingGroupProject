package com.smartlibrary.dao;

import com.smartlibrary.model.Notification;
import com.smartlibrary.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for NOTIFICATIONS table via JDBC.
 * 
 * Operations implemented:
 * - Insert overdue alert notifications
 * - Query notifications for member or librarian
 * - Mark notifications as read
 * - Count unread notifications
 * 
 * Assigned to: KM (Database Lead)
 */

public class NotificationDAO implements BaseDAO<Notification, String> {

    // Helper: Map ResultSet row to Notification
    private Notification mapRow(ResultSet rs) throws SQLException {
        Date notifDate = rs.getDate("notification_date");
        boolean read = rs.getInt("is_read") == 1;

        return new Notification(
            rs.getString("notification_id"),
            rs.getString("user_id"),
            rs.getString("loan_id"),
            rs.getString("message"),
            notifDate != null ? notifDate.toLocalDate() : null,
            read
        );
    }

    @Override
    public boolean insert(Notification notif) {
        String sql = "INSERT INTO NOTIFICATIONS (notification_id, user_id, loan_id, message, " +
                     "notification_date, is_read) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, notif.getNotificationId());
            stmt.setString(2, notif.getUserId());
            stmt.setString(3, notif.getLoanId());
            stmt.setString(4, notif.getMessage());
            stmt.setDate(5, notif.getNotificationDate() != null ? Date.valueOf(notif.getNotificationDate()) : new Date(System.currentTimeMillis()));
            stmt.setInt(6, notif.isRead() ? 1 : 0);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[NotificationDAO] Insert error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Notification notif) {
        String sql = "UPDATE NOTIFICATIONS SET user_id = ?, loan_id = ?, message = ?, " +
                     "notification_date = ?, is_read = ? WHERE notification_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, notif.getUserId());
            stmt.setString(2, notif.getLoanId());
            stmt.setString(3, notif.getMessage());
            stmt.setDate(4, notif.getNotificationDate() != null ? Date.valueOf(notif.getNotificationDate()) : null);
            stmt.setInt(5, notif.isRead() ? 1 : 0);
            stmt.setString(6, notif.getNotificationId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[NotificationDAO] Update error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(String notificationId) {
        String sql = "DELETE FROM NOTIFICATIONS WHERE notification_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, notificationId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[NotificationDAO] Delete error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Optional<Notification> findById(String notificationId) {
        String sql = "SELECT * FROM NOTIFICATIONS WHERE notification_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, notificationId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[NotificationDAO] findById error: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<Notification> findAll() {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT * FROM NOTIFICATIONS ORDER BY notification_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("[NotificationDAO] findAll error: " + e.getMessage());
        }
        return list;
    }

    // --- Specialized Operations ---

    /**
     * Query all notifications for a specific user (newest first).
     */
    public List<Notification> findByUserId(String userId) {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT * FROM NOTIFICATIONS WHERE user_id = ? ORDER BY notification_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[NotificationDAO] findByUserId error: " + e.getMessage());
        }
        return list;
    }

    /**
     * Query only unread notifications for a specific user.
     */
    public List<Notification> findUnreadByUserId(String userId) {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT * FROM NOTIFICATIONS WHERE user_id = ? AND is_read = 0 ORDER BY notification_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[NotificationDAO] findUnreadByUserId error: " + e.getMessage());
        }
        return list;
    }

    /**
     * Count unread notifications for a user (useful for badge counts on the dashboard).
     */
    public int countUnreadByUserId(String userId) {
        String sql = "SELECT COUNT(*) FROM NOTIFICATIONS WHERE user_id = ? AND is_read = 0";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("[NotificationDAO] countUnreadByUserId error: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Marks a specific notification as read.
     */
    public boolean markAsRead(String notificationId) {
        String sql = "UPDATE NOTIFICATIONS SET is_read = 1 WHERE notification_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, notificationId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[NotificationDAO] markAsRead error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Marks all notifications for a specific user as read.
     */
    public boolean markAllAsRead(String userId) {
        String sql = "UPDATE NOTIFICATIONS SET is_read = 1 WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[NotificationDAO] markAllAsRead error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Standalone main test runner.
     */
    public static void main(String[] args) {
        NotificationDAO notifDAO = new NotificationDAO();

        System.out.println("=== 1. Testing insert notification ===");
        Notification testNotif = new Notification(
            "TEST-NOTIF-01",
            "U002",
            null,
            "Your borrowed book is due tomorrow. Please return it on time.",
            null,
            false
        );

        boolean inserted = notifDAO.insert(testNotif);
        System.out.println("Inserted notification: " + inserted);
        System.out.println("Unread count for U002: " + notifDAO.countUnreadByUserId("U002"));

        System.out.println("\n=== 2. Testing markAsRead ===");
        boolean marked = notifDAO.markAsRead("TEST-NOTIF-01");
        System.out.println("Marked as read: " + marked);
        System.out.println("Unread count after reading: " + notifDAO.countUnreadByUserId("U002"));

        System.out.println("\n=== 3. Cleaning up test notification ===");
        boolean deleted = notifDAO.delete("TEST-NOTIF-01");
        System.out.println("Deleted test notification: " + deleted);

        DatabaseConnection.closeConnection();
    }
}
