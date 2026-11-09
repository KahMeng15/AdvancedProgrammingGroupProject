package com.smartlibrary.service;

import com.smartlibrary.model.Book;
import com.smartlibrary.model.enums.BookStatus;
import java.util.Locale;

/** All three conditions must match. Search is live over the loaded catalog. */
public class BookSearch {
    private BookSearch() { }

    public static boolean matches(Book book, String query, String category, BookStatus status) {
        String text = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        boolean textMatch = book.getTitle().toLowerCase(Locale.ROOT).contains(text)
                || book.getAuthor().toLowerCase(Locale.ROOT).contains(text)
                || book.getIsbn().toLowerCase(Locale.ROOT).contains(text);
        return textMatch && (category == null || category.equals(book.getCategory()))
                && (status == null || status == book.getStatus());
    }
}
