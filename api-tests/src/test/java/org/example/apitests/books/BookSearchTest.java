package org.example.apitests.books;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.common.mapper.TypeRef;
import io.restassured.path.json.JsonPath;
import org.example.apitests.framework.allure.AllureLabels;
import org.example.apitests.framework.client.BooksClient;
import org.example.apitests.framework.data.BookData;
import org.example.apitests.framework.extension.ApiTest;
import org.example.apitests.framework.model.Book;
import org.example.apitests.framework.model.Genre;
import org.example.apitests.framework.spec.RequestSpecs;
import org.example.apitests.framework.spec.ResponseSpecs;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Searches only within books created by this class (unique author) - independent of other tests.
 */
@ApiTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Epic(AllureLabels.EPIC_BOOKS)
@Feature("Search, pagination & GPath")
@Owner(AllureLabels.OWNER)
@DisplayName("Books - search, pagination and GPath expressions")
class BookSearchTest {

    private final BooksClient books = new BooksClient();
    private final String author = BookData.uniqueAuthor();
    private final List<Book> created = new ArrayList<>();

    @BeforeAll
    void createBooks() {
        created.add(create("Dragons of Dawn", Genre.FANTASY, 1990, "10.00"));
        created.add(create("Dragons of Dusk", Genre.FANTASY, 2005, "25.50"));
        created.add(create("Quantum Basics", Genre.SCIENCE, 2015, "40.00"));
        created.add(create("Ancient Rome", Genre.HISTORY, 2020, "5.25"));
    }

    @AfterAll
    void deleteBooks() {
        created.forEach(book -> books.delete(book.id()));
    }

    @Test
    @Story("Filtering")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Filter by author using a single query parameter")
    void filtersByAuthor() {
        given(RequestSpecs.json())
                .queryParam("author", author)
                .when()
                .get(BooksClient.BOOKS)
                .then()
                .spec(ResponseSpecs.json(200))
                .body("totalElements", equalTo(4))
                .body("content", hasSize(4))
                .body("content.author", everyItem(equalTo(author)));
    }

    @Test
    @Story("Filtering")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Combine filters with a query parameter map")
    void combinesFilters() {
        books.search(Map.of("author", author, "genre", Genre.FANTASY))
                .then()
                .spec(ResponseSpecs.json(200))
                .body("content", hasSize(2))
                .body("content.genre", everyItem(equalTo("FANTASY")))
                .body("content.title", hasItems("Dragons of Dawn", "Dragons of Dusk"));
    }

    @ParameterizedTest(name = "page {0} of size {1} contains {2} item(s)")
    @CsvSource({
            "0, 3, 3",
            "1, 3, 1",
            "2, 3, 0"
    })
    @Story("Pagination")
    @Severity(SeverityLevel.NORMAL)
    void paginates(int page, int size, int expectedItems) {
        books.search(Map.of("author", author, "page", page, "size", size))
                .then()
                .spec(ResponseSpecs.json(200))
                .body("page", equalTo(page))
                .body("size", equalTo(size))
                .body("totalPages", equalTo(2))
                .body("content", hasSize(expectedItems));
    }

    @Test
    @Story("GPath")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Groovy GPath: find, findAll, collect, sum, min, max, unique, rootPath")
    void gpathExpressions() {
        books.search(Map.of("author", author))
                .then()
                .rootPath("content")
                .body("findAll { it.price > 20 }.title", contains("Dragons of Dusk", "Quantum Basics"))
                .body("find { it.genre == 'SCIENCE' }.publishedYear", equalTo(2015))
                .body("collect { it.price }.sum()", closeTo(80.75, 0.001))
                .body("price.max()", equalTo(40.0))
                .body("publishedYear.min()", equalTo(1990))
                .body("findAll { it.publishedYear >= 2005 }.size()", equalTo(3))
                .body("genre.unique().sort()", contains("FANTASY", "HISTORY", "SCIENCE"))
                .body("tags.flatten().unique()", hasItems("generated"))
                .noRootPath()
                .body("totalElements", greaterThan(0));
    }

    @Test
    @Story("Extraction")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Extract typed values with path(), jsonPath() and TypeRef")
    void extractsTypedValues() {
        var extractable = books.search(Map.of("author", author)).then().extract();

        List<String> titles = extractable.path("content.title");
        JsonPath json = extractable.jsonPath();
        List<Book> content = json.getList("content", Book.class);
        Map<String, Object> raw = extractable.as(new TypeRef<>() {
        });
        int total = json.getInt("totalElements");

        assertThat(titles).containsExactly("Dragons of Dawn", "Dragons of Dusk", "Quantum Basics", "Ancient Rome");
        assertThat(content).extracting(Book::genre).contains(Genre.SCIENCE, Genre.HISTORY);
        assertThat(raw).containsKeys("content", "page", "size", "totalElements", "totalPages");
        assertThat(total).isEqualTo(4);
    }

    private Book create(String title, Genre genre, int year, String price) {
        return books.createAndExtract(BookData.validBook(author)
                .withTitle(title)
                .withGenre(genre)
                .withPublishedYear(year)
                .withPrice(new BigDecimal(price)));
    }
}
