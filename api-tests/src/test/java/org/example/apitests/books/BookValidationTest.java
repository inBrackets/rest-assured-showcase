package org.example.apitests.books;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.math.BigDecimal;
import java.util.Map;
import java.util.stream.Stream;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.http.ContentType;
import org.example.apitests.framework.allure.AllureLabels;
import org.example.apitests.framework.client.BooksClient;
import org.example.apitests.framework.data.BookData;
import org.example.apitests.framework.extension.ApiTest;
import org.example.apitests.framework.model.BookRequest;
import org.example.apitests.framework.model.Problem;
import org.example.apitests.framework.spec.RequestSpecs;
import org.example.apitests.framework.spec.ResponseSpecs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

@ApiTest
@Epic(AllureLabels.EPIC_BOOKS)
@Feature("Validation & error handling")
@Owner(AllureLabels.OWNER)
@DisplayName("Books - validation and error responses")
class BookValidationTest {

    private final BooksClient books = new BooksClient();

    static Stream<Arguments> invalidBooks() {
        BookRequest valid = BookData.validBook();
        return Stream.of(
                arguments(named("blank title", valid.withTitle(" ")), "title"),
                arguments(named("missing author", valid.withAuthor(null)), "author"),
                arguments(named("ISBN containing letters", valid.withIsbn("97801234ABCDE")), "isbn"),
                arguments(named("year before the printing press", valid.withPublishedYear(1200)), "publishedYear"),
                arguments(named("negative price", valid.withPrice(new BigDecimal("-1.00"))), "price"),
                arguments(named("missing genre", valid.withGenre(null)), "genre"));
    }

    @ParameterizedTest(name = "rejects book with {0}")
    @MethodSource("invalidBooks")
    @Story("Bean validation")
    @Severity(SeverityLevel.CRITICAL)
    void rejectsInvalidBook(BookRequest request, String invalidField) {
        Problem problem = books.create(request)
                .then()
                .spec(ResponseSpecs.problem(400))
                .extract().as(Problem.class);

        assertThat(problem.title()).isEqualTo("Validation failed");
        assertThat(problem.errors()).extracting(Problem.FieldViolation::field).contains(invalidField);
    }

    @ParameterizedTest(name = "rejects query parameter {0}={1}")
    @CsvSource({
            "page, -1",
            "page, abc",
            "size, 0",
            "size, 101",
            "genre, POETRY"
    })
    @Story("Query parameter validation")
    @Severity(SeverityLevel.NORMAL)
    void rejectsInvalidQueryParameters(String name, String value) {
        books.search(Map.of(name, value))
                .then()
                .spec(ResponseSpecs.problem(400));
    }

    @Test
    @Story("Not found")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Unknown id returns 404 problem details")
    void unknownBookReturns404() {
        books.get(Long.MAX_VALUE)
                .then()
                .spec(ResponseSpecs.problem(404))
                .body("title", equalTo("Resource not found"))
                .body("detail", containsString(String.valueOf(Long.MAX_VALUE)));
    }

    @Test
    @Story("Malformed requests")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Malformed JSON returns 400")
    void malformedJsonReturns400() {
        given(RequestSpecs.json())
                .body("{\"title\": ")
                .when()
                .post(BooksClient.BOOKS)
                .then()
                .spec(ResponseSpecs.problem(400));
    }

    @Test
    @Story("Malformed requests")
    @Severity(SeverityLevel.MINOR)
    @DisplayName("Unsupported content type returns 415")
    void unsupportedMediaTypeReturns415() {
        given(RequestSpecs.plain())
                .contentType(ContentType.TEXT)
                .body("just text")
                .when()
                .post(BooksClient.BOOKS)
                .then()
                .spec(ResponseSpecs.problem(415));
    }

    @Test
    @Story("Malformed requests")
    @Severity(SeverityLevel.MINOR)
    @DisplayName("Unsupported HTTP method returns 405 with Allow header")
    void unsupportedMethodReturns405() {
        given(RequestSpecs.json())
                .body(BookData.validBook())
                .when()
                .patch(BooksClient.BOOKS)
                .then()
                .spec(ResponseSpecs.problem(405))
                .header("Allow", containsString("GET"))
                .header("Allow", containsString("POST"));
    }
}
