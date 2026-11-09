package com.smartlibrary.dao;

import com.smartlibrary.model.Book;
import com.smartlibrary.model.enums.BookStatus;
import com.smartlibrary.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Implements KM's BookDAO skeleton. Proposed schema: database/books.sql. */
public class BookDAO implements BaseDAO<Book, String> {
    private static final String COLUMNS = "ASSET_NUMBER, TITLE, AUTHOR, ISBN, CATEGORY, "
            + "PUBLISHER, PUBLICATION_DATE, RACK_NUMBER, SHELF_NUMBER, DATE_ADDED, STATUS";

    @FunctionalInterface
    public interface ConnectionFactory {
        Connection open() throws SQLException;
    }
    private final ConnectionFactory connections;

    public BookDAO() { this(DatabaseConnection::getConnection); }
    public BookDAO(ConnectionFactory connections) { this.connections = connections; }

    public List<Book> findAll() throws SQLException {
        List<Book> books = new ArrayList<>();
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT " + COLUMNS + " FROM BOOKS ORDER BY TITLE, ASSET_NUMBER");
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) { books.add(readBook(rows)); }
        }
        return books;
    }

    public Book findById(String assetNumber) throws SQLException {
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT " + COLUMNS + " FROM BOOKS WHERE ASSET_NUMBER = ?")) {
            statement.setString(1, assetNumber);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? readBook(rows) : null;
            }
        }
    }

    public boolean insert(Book book) throws SQLException {
        if (book.getStatus() != BookStatus.AVAILABLE && book.getStatus() != BookStatus.LOST) {
            throw new IllegalArgumentException("New books must be AVAILABLE or LOST.");
        }
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO BOOKS (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            statement.setString(1, book.getAssetNumber());
            bindMetadata(statement, book, 2);
            return statement.executeUpdate() == 1;
        }
    }

    /** Expected status prevents an edit from undoing a concurrent borrow/return. */
    public boolean update(Book book, BookStatus expectedStatus) throws SQLException {
        if ((expectedStatus == BookStatus.BORROWED || expectedStatus == BookStatus.RESERVED)
                ? book.getStatus() != expectedStatus
                : book.getStatus() != BookStatus.AVAILABLE && book.getStatus() != BookStatus.LOST) {
            throw new IllegalArgumentException("Borrowed/reserved status belongs to the loan module.");
        }
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE BOOKS SET TITLE=?, AUTHOR=?, ISBN=?, CATEGORY=?, PUBLISHER=?, "
                     + "PUBLICATION_DATE=?, RACK_NUMBER=?, SHELF_NUMBER=?, DATE_ADDED=?, STATUS=? "
                     + "WHERE ASSET_NUMBER=? AND STATUS=?")) {
            bindMetadata(statement, book, 1);
            statement.setString(11, book.getAssetNumber());
            statement.setString(12, expectedStatus.name());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean update(Book book) throws SQLException {
        Book existing = findById(book.getAssetNumber());
        return existing != null && update(book, existing.getStatus());
    }

    public boolean delete(String assetNumber) throws SQLException {
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM BOOKS WHERE ASSET_NUMBER=? AND STATUS IN ('AVAILABLE', 'LOST')")) {
            statement.setString(1, assetNumber);
            // LOANS must reference BOOKS without ON DELETE CASCADE; history must survive.
            return statement.executeUpdate() == 1;
        }
    }

    private void bindMetadata(PreparedStatement statement, Book book, int start) throws SQLException {
        statement.setString(start, book.getTitle());
        statement.setString(start + 1, book.getAuthor());
        statement.setString(start + 2, book.getIsbn());
        statement.setString(start + 3, book.getCategory());
        statement.setString(start + 4, book.getPublisher());
        statement.setDate(start + 5, book.getPublicationDate() == null ? null
                : Date.valueOf(book.getPublicationDate()));
        statement.setString(start + 6, book.getRackNumber());
        statement.setString(start + 7, book.getShelfNumber());
        statement.setDate(start + 8, Date.valueOf(book.getDateAdded()));
        statement.setString(start + 9, book.getStatus().name());
    }

    private Book readBook(ResultSet row) throws SQLException {
        try {
            Date published = row.getDate("PUBLICATION_DATE");
            Date added = row.getDate("DATE_ADDED");
            return new Book(row.getString("ASSET_NUMBER"), row.getString("TITLE"),
                    row.getString("AUTHOR"), row.getString("ISBN"), row.getString("CATEGORY"),
                    row.getString("PUBLISHER"), published == null ? null : published.toLocalDate(),
                    row.getString("RACK_NUMBER"), row.getString("SHELF_NUMBER"),
                    added == null ? null : added.toLocalDate(), BookStatus.valueOf(row.getString("STATUS")));
        } catch (IllegalArgumentException | NullPointerException error) {
            throw new SQLException("BOOKS contains an invalid date, status or required field.", error);
        }
    }
}
