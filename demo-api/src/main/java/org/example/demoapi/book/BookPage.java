package org.example.demoapi.book;

import java.util.List;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

@JacksonXmlRootElement(localName = "page")
public record BookPage(
        @JacksonXmlElementWrapper(localName = "content")
        @JacksonXmlProperty(localName = "book")
        List<Book> content,
        int page,
        int size,
        long totalElements,
        int totalPages) {
}
