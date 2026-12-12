package org.example.demoapi.book;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Create / replace payload (JSON or XML).
 * <p>
 * Note: unlike {@link Book}, {@code tags} carries no {@code @JacksonXmlProperty(localName = "tag")} -
 * Jackson cannot match a renamed record component to its creator parameter when deserializing XML.
 */
public record BookRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 100) String author,
        @NotBlank @Pattern(regexp = "\\d{13}", message = "must be a 13-digit ISBN") String isbn,
        @NotNull @Min(1450) @Max(2100) Integer publishedYear,
        @NotNull @PositiveOrZero @Digits(integer = 6, fraction = 2) BigDecimal price,
        @NotNull Genre genre,
        @Size(max = 10) List<@NotBlank String> tags) {

    Book toBook(Long id) {
        return new Book(id, title, author, isbn, publishedYear, price, genre, tags);
    }
}
