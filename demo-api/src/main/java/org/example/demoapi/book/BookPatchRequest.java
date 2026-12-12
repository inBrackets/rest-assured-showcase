package org.example.demoapi.book;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Partial update - {@code null} fields are left unchanged.
 */
public record BookPatchRequest(
        @Size(min = 1, max = 200) String title,
        @Size(min = 1, max = 100) String author,
        @PositiveOrZero @Digits(integer = 6, fraction = 2) BigDecimal price,
        @Size(max = 10) List<String> tags) {

    Book applyTo(Book book) {
        return new Book(
                book.id(),
                title != null ? title : book.title(),
                author != null ? author : book.author(),
                book.isbn(),
                book.publishedYear(),
                price != null ? price : book.price(),
                book.genre(),
                tags != null ? tags : book.tags());
    }
}
