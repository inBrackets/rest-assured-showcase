package org.example.apitests.framework.model;

import java.math.BigDecimal;
import java.util.List;

public record BookRequest(String title, String author, String isbn, Integer publishedYear, BigDecimal price,
                          Genre genre, List<String> tags) {

    public BookRequest withTitle(String value) {
        return new BookRequest(value, author, isbn, publishedYear, price, genre, tags);
    }

    public BookRequest withAuthor(String value) {
        return new BookRequest(title, value, isbn, publishedYear, price, genre, tags);
    }

    public BookRequest withIsbn(String value) {
        return new BookRequest(title, author, value, publishedYear, price, genre, tags);
    }

    public BookRequest withPublishedYear(Integer value) {
        return new BookRequest(title, author, isbn, value, price, genre, tags);
    }

    public BookRequest withPrice(BigDecimal value) {
        return new BookRequest(title, author, isbn, publishedYear, value, genre, tags);
    }

    public BookRequest withGenre(Genre value) {
        return new BookRequest(title, author, isbn, publishedYear, price, value, tags);
    }
}
