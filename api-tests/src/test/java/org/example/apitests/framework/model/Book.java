package org.example.apitests.framework.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * Test-side view of a book. Intentionally not shared with the application - the tests must
 * describe the public contract independently from the implementation.
 */
public record Book(Long id, String title, String author, String isbn, Integer publishedYear, BigDecimal price,
                   Genre genre, List<String> tags) {
}
