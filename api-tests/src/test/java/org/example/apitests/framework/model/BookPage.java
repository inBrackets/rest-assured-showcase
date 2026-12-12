package org.example.apitests.framework.model;

import java.util.List;

public record BookPage(List<Book> content, int page, int size, long totalElements, int totalPages) {
}
