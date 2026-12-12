package org.example.apitests.framework.data;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.datafaker.Faker;
import org.example.apitests.framework.model.BookRequest;
import org.example.apitests.framework.model.Genre;

/**
 * Test data factory. Every book gets a unique author so tests can filter on "their" data only and
 * stay independent of each other (and safe to run in parallel).
 */
public final class BookData {

    private static final ThreadLocal<Faker> FAKER = ThreadLocal.withInitial(Faker::new);

    private BookData() {
    }

    public static BookRequest validBook() {
        return validBook(uniqueAuthor());
    }

    public static BookRequest validBook(String author) {
        Faker faker = FAKER.get();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Genre[] genres = Genre.values();
        return new BookRequest(
                faker.book().title(),
                author,
                isbn13(),
                random.nextInt(1900, 2025),
                BigDecimal.valueOf(random.nextDouble(5, 120)).setScale(2, RoundingMode.HALF_UP),
                genres[random.nextInt(genres.length)],
                List.of("generated", "api-test"));
    }

    public static String uniqueAuthor() {
        return FAKER.get().book().author() + " " + UUID.randomUUID().toString().substring(0, 8);
    }

    public static String isbn13() {
        StringBuilder isbn = new StringBuilder("978");
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < 10; i++) {
            isbn.append(random.nextInt(10));
        }
        return isbn.toString();
    }
}
