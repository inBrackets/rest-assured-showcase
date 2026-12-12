package org.example.apitests.books;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.notNullValue;

import java.math.BigDecimal;
import java.util.Map;

import io.qameta.allure.Allure;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.example.apitests.framework.allure.AllureLabels;
import org.example.apitests.framework.client.BooksClient;
import org.example.apitests.framework.data.BookData;
import org.example.apitests.framework.extension.ApiTest;
import org.example.apitests.framework.model.Book;
import org.example.apitests.framework.model.BookRequest;
import org.example.apitests.framework.spec.ResponseSpecs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@ApiTest
@Epic(AllureLabels.EPIC_BOOKS)
@Feature("CRUD")
@Owner(AllureLabels.OWNER)
@DisplayName("Books - CRUD operations")
class BookCrudTest {

    private final BooksClient books = new BooksClient();

    @Test
    @Tag("smoke")
    @Story("Create")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("POST creates a book, returns 201 with Location header and the stored representation")
    void createsBook() {
        BookRequest request = BookData.validBook();

        Book created = books.create(request)
                .then()
                .spec(ResponseSpecs.json(201))
                .header("Location", matchesPattern(".*/api/books/\\d+$"))
                .body("id", notNullValue())
                .extract().as(Book.class);

        assertThat(created)
                .usingRecursiveComparison()
                .withComparatorForType(BigDecimal::compareTo, BigDecimal.class)
                .ignoringFields("id")
                .isEqualTo(request);
    }

    @Test
    @Tag("smoke")
    @Story("Read")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("GET by id returns the previously created book")
    void getsBookById() {
        Book created = books.createAndExtract(BookData.validBook());

        Book fetched = books.get(created.id())
                .then()
                .spec(ResponseSpecs.json(200))
                .body("title", equalTo(created.title()))
                .body("isbn", equalTo(created.isbn()))
                .extract().as(Book.class);

        assertThat(fetched).isEqualTo(created);
    }

    @Test
    @Story("Update")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("PUT replaces every field of an existing book")
    void replacesBook() {
        Book created = books.createAndExtract(BookData.validBook());
        BookRequest replacement = BookData.validBook();

        books.replace(created.id(), replacement)
                .then()
                .spec(ResponseSpecs.json(200))
                .body("id", equalTo(created.id().intValue()))
                .body("title", equalTo(replacement.title()))
                .body("author", equalTo(replacement.author()));

        books.get(created.id())
                .then()
                .body("title", equalTo(replacement.title()));
    }

    @Test
    @Story("Update")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("PATCH changes only the supplied fields")
    void patchesBook() {
        Book created = books.createAndExtract(BookData.validBook());

        books.patch(created.id(), Map.of("price", 9.99))
                .then()
                .spec(ResponseSpecs.json(200))
                .body("price", equalTo(9.99))
                .body("title", equalTo(created.title()))
                .body("author", equalTo(created.author()));
    }

    @Test
    @Story("Delete")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("DELETE removes the book - subsequent GET returns 404")
    void deletesBook() {
        Book created = books.createAndExtract(BookData.validBook());

        books.delete(created.id())
                .then()
                .statusCode(204)
                .body(emptyString());

        books.get(created.id())
                .then()
                .spec(ResponseSpecs.problem(404));
    }

    @Test
    @Story("Lifecycle")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Full lifecycle expressed as Allure lambda steps")
    void fullLifecycle() {
        BookRequest request = BookData.validBook();

        long id = Allure.step("Create a book", () -> books.createAndExtract(request).id());

        Allure.step("Rename it", step -> {
            step.parameter("id", id);
            books.patch(id, Map.of("title", "Renamed")).then().statusCode(200);
        });

        Allure.step("Verify the new title", () ->
                books.get(id).then().body("title", equalTo("Renamed")));

        Allure.step("Delete it", () -> books.delete(id).then().statusCode(204));

        Allure.step("Verify it is gone", () -> books.get(id).then().statusCode(404));
    }
}
