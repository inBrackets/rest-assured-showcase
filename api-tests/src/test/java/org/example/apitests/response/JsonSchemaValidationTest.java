package org.example.apitests.response;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.jsv.JsonSchemaValidatorSettings.settings;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.not;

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
import org.example.apitests.framework.spec.RequestSpecs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@ApiTest
@Epic(AllureLabels.EPIC_RESPONSES)
@Feature("JSON schema validation")
@Owner(AllureLabels.OWNER)
@Severity(SeverityLevel.CRITICAL)
@DisplayName("Contract - JSON schema validation")
class JsonSchemaValidationTest {

    private static final String BOOK_SCHEMA = "schemas/book.schema.json";
    private static final String PAGE_SCHEMA = "schemas/book-page.schema.json";
    private static final String PROBLEM_SCHEMA = "schemas/problem.schema.json";

    private final BooksClient books = new BooksClient();

    @Test
    @Tag("contract")
    @Story("Resource schema")
    @DisplayName("Created book matches the Book schema")
    void bookMatchesSchema() {
        books.create(BookData.validBook())
                .then()
                .statusCode(201)
                .body(matchesJsonSchemaInClasspath(BOOK_SCHEMA));
    }

    @Test
    @Tag("contract")
    @Story("Collection schema")
    @DisplayName("Search result matches the BookPage schema")
    void pageMatchesSchema() {
        books.createAndExtract(BookData.validBook());

        given(RequestSpecs.json())
                .queryParam("size", 5)
                .when()
                .get(BooksClient.BOOKS)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(PAGE_SCHEMA));
    }

    @Test
    @Tag("contract")
    @Story("Error schema")
    @DisplayName("Error responses match the problem details schema")
    void problemMatchesSchema() {
        books.create(BookData.validBook().withTitle(""))
                .then()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath(PROBLEM_SCHEMA));
    }

    @Test
    @Story("Standalone validation")
    @DisplayName("The schema matcher also works on plain strings and detects violations")
    void standaloneValidationDetectsViolations() {
        String valid = """
                {"id": 1, "title": "T", "author": "A", "isbn": "9780000000000",
                 "publishedYear": 2000, "price": 1.5, "genre": "SCIENCE", "tags": []}
                """;
        String missingFieldAndBadIsbn = """
                {"id": 1, "title": "T", "isbn": "12", "publishedYear": 2000,
                 "price": 1.5, "genre": "SCIENCE", "tags": []}
                """;

        assertThat(valid, matchesJsonSchemaInClasspath(BOOK_SCHEMA));
        assertThat(missingFieldAndBadIsbn, not(matchesJsonSchemaInClasspath(BOOK_SCHEMA)));
    }

    @Test
    @Story("Validator settings")
    @DisplayName("Validator behaviour is configurable via JsonSchemaValidatorSettings")
    void customValidatorSettings() {
        books.create(BookData.validBook())
                .then()
                .body(matchesJsonSchemaInClasspath(BOOK_SCHEMA)
                        .using(settings().with().checkedValidation(true)));
    }
}
