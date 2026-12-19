package com.smartlibrary.dao;

import com.smartlibrary.model.Librarian;
import com.smartlibrary.model.Member;
import com.smartlibrary.model.Person;
import com.smartlibrary.model.Staff;
import com.smartlibrary.model.Student;
import com.smartlibrary.model.enums.UserType;
import com.smartlibrary.util.DatabaseConnection;
import com.smartlibrary.util.PasswordHasher;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for USERS & MEMBERS table operations via JDBC.
 * Supports polymorphic mapping between Person, Member, Student, Staff, and Librarian.
 * 
 * Operations implemented:
 * - Register new member (Student / Staff)
 * - Update member details
 * - Remove member
 * - Query member by User ID / Student ID / Staff ID
 * - Authentication validation (login) for all Person types
 * 
 * Assigned to: KM (Database Lead)
 */

public class MemberDAO implements BaseDAO<Member, String> {

    /**
     * Polymorphic row mapper: maps a ResultSet row into the appropriate Member subclass (Student or Staff).
     */
    private Member mapMemberRow(ResultSet rs) throws SQLException {
        String userTypeStr = rs.getString("user_type");
        UserType userType = userTypeStr != null ? UserType.valueOf(userTypeStr) : UserType.STUDENT;

        Date startDate = rs.getDate("membership_start_date");
        Date endDate = rs.getDate("membership_end_date");
        String userId = rs.getString("user_id");
        String username = rs.getString("username");
        String passwordHash = rs.getString("password_hash");

        // Use student/staff ID as the login username when none is set
        if (username == null || username.trim().isEmpty()) {
            String identityId = userType == UserType.STAFF
                    ? rs.getString("staff_id")
                    : rs.getString("student_id");
            username = (identityId != null && !identityId.trim().isEmpty())
                    ? identityId : userId;
        }
        if (passwordHash == null || passwordHash.trim().isEmpty()) {
            passwordHash = "password123";
        }

        if (userType == UserType.STAFF) {
            return new Staff(
                userId,
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("contact_number"),
                username,
                passwordHash,
                startDate != null ? startDate.toLocalDate() : null,
                endDate != null ? endDate.toLocalDate() : null,
                rs.getString("staff_id")
            );
        } else {
            // Default to Student for member queries
            return new Student(
                userId,
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("contact_number"),
                username,
                passwordHash,
                startDate != null ? startDate.toLocalDate() : null,
                endDate != null ? endDate.toLocalDate() : null,
                rs.getString("student_id")
            );
        }
    }

    /**
     * Maps a row to any Person type (including Librarian). Useful for login authentication.
     */
    private Person mapPersonRow(ResultSet rs) throws SQLException {
        String userTypeStr = rs.getString("user_type");
        UserType userType = userTypeStr != null ? UserType.valueOf(userTypeStr) : UserType.STUDENT;

        if (userType == UserType.LIBRARIAN) {
            return new Librarian(
                rs.getString("user_id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("contact_number"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("staff_id")
            );
        }
        return mapMemberRow(rs);
    }

    @Override
    public boolean insert(Member member) {
        String sql = "INSERT INTO USERS (user_id, name, user_type, email, contact_number, " +
                     "username, password_hash, membership_start_date, membership_end_date, " +
                     "student_id, staff_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, member.getUserId());
            stmt.setString(2, member.getName());
            stmt.setString(3, member.getUserType().name());
            stmt.setString(4, member.getEmail());
            stmt.setString(5, member.getContactNumber());
            stmt.setString(6, member.getUsername());
            stmt.setString(7, PasswordHasher.hash(member.getPasswordHash()));
            stmt.setDate(8, member.getMembershipStartDate() != null ? Date.valueOf(member.getMembershipStartDate()) : new Date(System.currentTimeMillis()));
            stmt.setDate(9, member.getMembershipEndDate() != null ? Date.valueOf(member.getMembershipEndDate()) : null);

            if (member instanceof Student) {
                stmt.setString(10, ((Student) member).getStudentId());
                stmt.setString(11, null);
            } else if (member instanceof Staff) {
                stmt.setString(10, null);
                stmt.setString(11, ((Staff) member).getStaffId());
            } else {
                stmt.setString(10, null);
                stmt.setString(11, null);
            }

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[MemberDAO] Insert error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Member member) {
        String sql = "UPDATE USERS SET name = ?, email = ?, contact_number = ?, username = ?, " +
                     "password_hash = ?, membership_start_date = ?, membership_end_date = ?, " +
                     "student_id = ?, staff_id = ? WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, member.getName());
            stmt.setString(2, member.getEmail());
            stmt.setString(3, member.getContactNumber());
            stmt.setString(4, member.getUsername());
            stmt.setString(5, PasswordHasher.upgradeIfNeeded(member.getPasswordHash()));
            stmt.setDate(6, member.getMembershipStartDate() != null ? Date.valueOf(member.getMembershipStartDate()) : null);
            stmt.setDate(7, member.getMembershipEndDate() != null ? Date.valueOf(member.getMembershipEndDate()) : null);

            if (member instanceof Student) {
                stmt.setString(8, ((Student) member).getStudentId());
                stmt.setString(9, null);
            } else if (member instanceof Staff) {
                stmt.setString(8, null);
                stmt.setString(9, ((Staff) member).getStaffId());
            } else {
                stmt.setString(8, null);
                stmt.setString(9, null);
            }

            stmt.setString(10, member.getUserId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[MemberDAO] Update error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(String userId) {
        String sql = "DELETE FROM USERS WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[MemberDAO] Delete error: " + e.getMessage());
            return false;
        }
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM USERS WHERE user_type IN ('STUDENT', 'STAFF')";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[MemberDAO] countAll error: " + e.getMessage());
        }
        return 0;
    }

    @Override
    public Optional<Member> findById(String userId) {
        String sql = "SELECT * FROM USERS WHERE user_id = ? AND user_type IN ('STUDENT', 'STAFF')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapMemberRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[MemberDAO] findById error: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<Member> findAll() {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT * FROM USERS WHERE user_type IN ('STUDENT', 'STAFF') ORDER BY name ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                try {
                    members.add(mapMemberRow(rs));
                } catch (RuntimeException e) {
                    System.err.println("[MemberDAO] Skipping invalid member row: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.err.println("[MemberDAO] findAll error: " + e.getMessage());
        }
        return members;
    }

    // --- Specialized Queries ---

    /**
     * Find a student by student ID (e.g., TP012345).
     */
    public Optional<Student> findByStudentId(String studentId) {
        String sql = "SELECT * FROM USERS WHERE student_id = ? AND user_type = 'STUDENT'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Member member = mapMemberRow(rs);
                    if (member instanceof Student) {
                        return Optional.of((Student) member);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[MemberDAO] findByStudentId error: " + e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * Find a staff member by staff ID.
     */
    public Optional<Staff> findByStaffId(String staffId) {
        String sql = "SELECT * FROM USERS WHERE staff_id = ? AND user_type = 'STAFF'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, staffId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Member member = mapMemberRow(rs);
                    if (member instanceof Staff) {
                        return Optional.of((Staff) member);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[MemberDAO] findByStaffId error: " + e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * Returns true if the given ID is already used as a user ID, student ID, or staff ID.
     * One query instead of three lookups, used by the sign-up form.
     */
    public boolean identityExists(String id) {
        String sql = "SELECT 1 FROM USERS WHERE user_id = ? OR student_id = ? OR staff_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 3; i++) {
                stmt.setString(i, id);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("[MemberDAO] identityExists error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Live search members by name, email, student ID, or staff ID.
     */
    public List<Member> search(String keyword) {
        List<Member> results = new ArrayList<>();
        String sql = "SELECT * FROM USERS WHERE user_type IN ('STUDENT', 'STAFF') AND (" +
                     "LOWER(name) LIKE ? OR LOWER(email) LIKE ? OR LOWER(student_id) LIKE ? OR LOWER(staff_id) LIKE ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String pattern = "%" + (keyword == null ? "" : keyword.trim().toLowerCase()) + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);
            stmt.setString(4, pattern);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapMemberRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[MemberDAO] search error: " + e.getMessage());
        }
        return results;
    }

    /**
     * Authenticates ANY user (Librarian, Student, or Staff) by username and password.
     * Looks the user up by username, then verifies the password through
     * PasswordHasher (which also accepts legacy plain-text rows and lets us
     * upgrade them to hashes). Returns Optional<Person> for SessionContext.
     */
    public Optional<Person> authenticate(String username, String password) {
        String sql = "SELECT * FROM USERS WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String stored = rs.getString("password_hash");
                    if (PasswordHasher.matches(password, stored)) {
                        Person user = mapPersonRow(rs);

                        // One-time upgrade: replace a legacy plain-text
                        // password with its hash after a successful login
                        if (!PasswordHasher.isHashed(stored)) {
                            upgradePasswordHash(username, password);
                        }
                        return Optional.of(user);
                    }
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            System.err.println("[MemberDAO] authenticate error: " + e.getMessage());
            throw new IllegalStateException("Database unavailable", e);
        }
    }

    /** Replaces a legacy plain-text password with its hash. */
    private void upgradePasswordHash(String username, String plainPassword) {
        String sql = "UPDATE USERS SET password_hash = ? WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, PasswordHasher.hash(plainPassword));
            stmt.setString(2, username);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[MemberDAO] password upgrade error: " + e.getMessage());
        }
    }

    /**
     * Standalone main test runner.
     */
    public static void main(String[] args) {
        MemberDAO dao = new MemberDAO();

        System.out.println("=== 1. Testing authenticate (admin / password123) ===");
        Optional<Person> admin = dao.authenticate("admin", "password123");
        admin.ifPresentOrElse(
            p -> System.out.println("Login Success: " + p + " (Is Librarian: " + (p instanceof Librarian) + ")"),
            () -> System.err.println("Login Failed!")
        );

        System.out.println("\n=== 2. Testing findAll() Members ===");
        List<Member> members = dao.findAll();
        System.out.println("Total members found: " + members.size());
        members.forEach(m -> System.out.println("  -> " + m + " (Limit: " + m.getLoanLimit() + ")"));

        System.out.println("\n=== 3. Testing insert, findById & delete (Staff member) ===");
        Staff testStaff = new Staff(
            "TEST-STAFF",
            "Prof. Alan Turing",
            "alan@example.edu.my",
            "019-1122334",
            "aturing",
            "staffpass",
            null,
            null,
            "STF999"
        );

        boolean inserted = dao.insert(testStaff);
        System.out.println("Inserted staff: " + inserted);

        Optional<Member> found = dao.findById("TEST-STAFF");
        found.ifPresent(m -> System.out.println("Found inserted: " + m + " (Limit: " + m.getLoanLimit() + ")"));

        boolean deleted = dao.delete("TEST-STAFF");
        System.out.println("Deleted test staff: " + deleted);

        DatabaseConnection.closeConnection();
    }
}
