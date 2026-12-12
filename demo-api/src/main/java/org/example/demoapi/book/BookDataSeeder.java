package org.example.demoapi.book;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Seeds a few books so the API is explorable right after {@code bootRun}. Tests never rely on this data.
 */
@Component
@ConditionalOnProperty(name = "demo.seed-data", havingValue = "true", matchIfMissing = true)
class BookDataSeeder implements ApplicationRunner {

    private final BookService service;

    BookDataSeeder(BookService service) {
        this.service = service;
    }

    @Override
    public void run(ApplicationArguments args) {
        List.of(
                new BookRequest("Dune", "Frank Herbert", "9780441013593", 1965, new BigDecimal("9.99"),
                        Genre.FICTION, List.of("classic", "space")),
                new BookRequest("A Brief History of Time", "Stephen Hawking", "9780553380163", 1988,
                        new BigDecimal("14.50"), Genre.SCIENCE, List.of("physics")),
                new BookRequest("The Hobbit", "J.R.R. Tolkien", "9780547928227", 1937, new BigDecimal("11.25"),
                        Genre.FANTASY, List.of("classic", "dragons"))
        ).forEach(service::create);
    }
}
