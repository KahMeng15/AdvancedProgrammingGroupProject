package com.smartlibrary.model;

import com.smartlibrary.model.enums.BookStatus;
import java.time.LocalDate;
import java.util.Objects;

/** One physical copy, identified by assetNumber. Copies may share an ISBN. */
public class Book {
    private final String assetNumber, title, author, isbn, category, publisher;
    private final String rackNumber, shelfNumber;
    private final LocalDate publicationDate, dateAdded;
    private final BookStatus status;

    public Book(String assetNumber, String title, String author, String isbn,
                String category, String publisher, LocalDate publicationDate,
                String rackNumber, String shelfNumber, LocalDate dateAdded, BookStatus status) {
        this.assetNumber = required(assetNumber, "Asset number", 50);
        this.title = required(title, "Title", 200);
        this.author = required(author, "Author", 150);
        this.isbn = required(isbn, "ISBN", 30);
        this.category = required(category, "Category", 100);
        this.publisher = optional(publisher, "Publisher", 150);
        this.publicationDate = publicationDate;
        this.rackNumber = optional(rackNumber, "Rack number", 50);
        this.shelfNumber = optional(shelfNumber, "Shelf number", 50);
        this.dateAdded = Objects.requireNonNull(dateAdded, "Date added is required.");
        this.status = Objects.requireNonNull(status, "Status is required.");
        if (publicationDate != null && publicationDate.isAfter(dateAdded)) {
            throw new IllegalArgumentException("Publication date cannot be after date added.");
        }
    }

    private static String required(String value, String name, int max) {
        String result = optional(value, name, max);
        if (result.isEmpty()) { throw new IllegalArgumentException(name + " is required."); }
        return result;
    }

    private static String optional(String value, String name, int max) {
        String result = value == null ? "" : value.trim();
        if (result.length() > max) {
            throw new IllegalArgumentException(name + " must be at most " + max + " characters.");
        }
        return result;
    }

    public String getAssetNumber() { return assetNumber; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getIsbn() { return isbn; }
    public String getCategory() { return category; }
    public String getPublisher() { return publisher; }
    public LocalDate getPublicationDate() { return publicationDate; }
    public String getRackNumber() { return rackNumber; }
    public String getShelfNumber() { return shelfNumber; }
    public LocalDate getDateAdded() { return dateAdded; }
    public BookStatus getStatus() { return status; }
    public boolean isAvailable() { return status == BookStatus.AVAILABLE; }
}
