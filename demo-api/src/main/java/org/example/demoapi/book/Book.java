package org.example.demoapi.book;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

@JacksonXmlRootElement(localName = "book")
public record Book(
        Long id,
        String title,
        String author,
        String isbn,
        int publishedYear,
        BigDecimal price,
        Genre genre,
        @JacksonXmlElementWrapper(localName = "tags")
        @JacksonXmlProperty(localName = "tag")
        List<String> tags) {

    public Book {
        tags = tags == null ? List.of() : List.copyOf(tags);
    }

    Book withId(long newId) {
        return new Book(newId, title, author, isbn, publishedYear, price, genre, tags);
    }
}
