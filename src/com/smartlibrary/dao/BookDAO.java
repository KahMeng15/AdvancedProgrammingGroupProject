package com.smartlibrary.dao;

import com.smartlibrary.model.Book;
import com.smartlibrary.model.enums.BookStatus;
import com.smartlibrary.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for BOOKS table operations via JDBC.
 * 
 * Operations implemented:
 * - CRUD operations (insert, update, delete, findById, findAll)
 * - Live search by title, author, ISBN
 * - Filter by category and status
 * 
 * Assigned to: KM (Database Lead)
 */

public class BookDAO implements BaseDAO<Book, String> {

    // Helper: Map a single ResultSet row into a Book object
    private Book mapRow(ResultSet rs) throws SQLException {
        Date pubDate = rs.getDate("publication_date");
        Date addDate = rs.getDate("date_added");

        return new Book(
            rs.getString("asset_number"),
            rs.getString("title"),
            rs.getString("author"),
            rs.getString("isbn"),
            rs.getString("category"),
            rs.getString("publisher"),
            pubDate != null ? pubDate.toLocalDate() : null,
            rs.getString("rack_number"),
            rs.getString("shelf_number"),
            addDate != null ? addDate.toLocalDate() : null,
            rs.getString("status") != null ? BookStatus.valueOf(rs.getString("status")) : BookStatus.AVAILABLE
        );
    }

    @Override
    public boolean insert(Book book) {
        String sql = "INSERT INTO BOOKS (asset_number, title, author, isbn, category, publisher, " +
                     "publication_date, rack_number, shelf_number, date_added, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, book.getAssetNumber());
            stmt.setString(2, book.getTitle());
            stmt.setString(3, book.getAuthor());
            stmt.setString(4, book.getIsbn());
            stmt.setString(5, book.getCategory());
            stmt.setString(6, book.getPublisher());
            stmt.setDate(7, book.getPublicationDate() != null ? Date.valueOf(book.getPublicationDate()) : null);
            stmt.setString(8, book.getRackNumber());
            stmt.setString(9, book.getShelfNumber());
            stmt.setDate(10, book.getDateAdded() != null ? Date.valueOf(book.getDateAdded()) : new Date(System.currentTimeMillis()));
            stmt.setString(11, book.getStatus() != null ? book.getStatus().name() : BookStatus.AVAILABLE.name());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[BookDAO] Insert error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Book book) {
        String sql = "UPDATE BOOKS SET title = ?, author = ?, isbn = ?, category = ?, " +
                     "publisher = ?, publication_date = ?, rack_number = ?, shelf_number = ?, status = ? " +
                     "WHERE asset_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, book.getTitle());
            stmt.setString(2, book.getAuthor());
            stmt.setString(3, book.getIsbn());
            stmt.setString(4, book.getCategory());
            stmt.setString(5, book.getPublisher());
            stmt.setDate(6, book.getPublicationDate() != null ? Date.valueOf(book.getPublicationDate()) : null);
            stmt.setString(7, book.getRackNumber());
            stmt.setString(8, book.getShelfNumber());
            stmt.setString(9, book.getStatus() != null ? book.getStatus().name() : BookStatus.AVAILABLE.name());
            stmt.setString(10, book.getAssetNumber());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[BookDAO] Update error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(String assetNumber) {
        String sql = "DELETE FROM BOOKS WHERE asset_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, assetNumber);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[BookDAO] Delete error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Optional<Book> findById(String assetNumber) {
        String sql = "SELECT * FROM BOOKS WHERE asset_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, assetNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[BookDAO] findById error: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<Book> findAll() {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM BOOKS ORDER BY title ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                books.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("[BookDAO] findAll error: " + e.getMessage());
        }
        return books;
    }

    // --- Custom Domain Queries ---

    /**
     * Search books matching title, author, or ISBN (case-insensitive).
     */
    public List<Book> search(String keyword) {
        List<Book> results = new ArrayList<>();
        String sql = "SELECT * FROM BOOKS WHERE LOWER(title) LIKE ? OR LOWER(author) LIKE ? OR isbn LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String pattern = "%" + (keyword == null ? "" : keyword.trim().toLowerCase()) + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[BookDAO] Search error: " + e.getMessage());
        }
        return results;
    }

    /**
     * Filter books by category.
     */
    public List<Book> findByCategory(String category) {
        List<Book> results = new ArrayList<>();
        String sql = "SELECT * FROM BOOKS WHERE LOWER(category) = LOWER(?) ORDER BY title ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, category);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[BookDAO] findByCategory error: " + e.getMessage());
        }
        return results;
    }

    /**
     * Filter books by status (AVAILABLE, BORROWED, RESERVED, LOST).
     */
    public List<Book> findByStatus(BookStatus status) {
        List<Book> results = new ArrayList<>();
        String sql = "SELECT * FROM BOOKS WHERE status = ? ORDER BY title ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status.name());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[BookDAO] findByStatus error: " + e.getMessage());
        }
        return results;
    }

    public int countAll() {
        return count("SELECT COUNT(*) FROM BOOKS");
    }

    public int countByStatus(BookStatus status) {
        String sql = "SELECT COUNT(*) FROM BOOKS WHERE status = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status.name());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("[BookDAO] countByStatus error: " + e.getMessage());
        }
        return 0;
    }

    private int count(String sql) {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[BookDAO] count error: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Standalone main method to test BookDAO operations against Oracle DB.
     */
    public static void main(String[] args) {
        BookDAO bookDAO = new BookDAO();

        System.out.println("=== 1. Testing findAll() ===");
        List<Book> allBooks = bookDAO.findAll();
        System.out.println("Total books found: " + allBooks.size());
        allBooks.forEach(b -> System.out.println("  -> " + b));

        System.out.println("\n=== 2. Testing findById('B001') ===");
        Optional<Book> book1 = bookDAO.findById("B001");
        book1.ifPresentOrElse(
            b -> System.out.println("Found: " + b),
            () -> System.out.println("Book B001 not found.")
        );

        System.out.println("\n=== 3. Testing search('Code') ===");
        List<Book> searchResults = bookDAO.search("Code");
        searchResults.forEach(b -> System.out.println("  -> " + b));

        System.out.println("\n=== 4. Testing insert() & delete() ===");
        Book testBook = new Book(
            "TEST-001",
            "Effective Java (Testing)",
            "Joshua Bloch",
            "9780134685991",
            "Computer Science",
            "Addison-Wesley",
            null,
            "R-09",
            "S-01",
            LocalDate.now(),
            BookStatus.AVAILABLE
        );

        boolean inserted = bookDAO.insert(testBook);
        System.out.println("Inserted test book: " + inserted);

        boolean deleted = bookDAO.delete("TEST-001");
        System.out.println("Deleted test book: " + deleted);

        DatabaseConnection.closeConnection();
    }
}
