package org.example.apitests.response;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasXPath;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.http.ContentType;
import io.restassured.path.xml.XmlPath;
import org.example.apitests.framework.allure.AllureLabels;
import org.example.apitests.framework.client.BooksClient;
import org.example.apitests.framework.data.BookData;
import org.example.apitests.framework.extension.ApiTest;
import org.example.apitests.framework.model.Book;
import org.example.apitests.framework.spec.RequestSpecs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@ApiTest
@Epic(AllureLabels.EPIC_RESPONSES)
@Feature("XML")
@Owner(AllureLabels.OWNER)
@Severity(SeverityLevel.NORMAL)
@DisplayName("XML - content negotiation, XmlPath and XPath")
class XmlResponseTest {

    private final BooksClient books = new BooksClient();

    @Test
    @Story("Content negotiation")
    @DisplayName("Accept: application/xml returns XML queryable with GPath and XPath")
    void returnsXmlWhenRequested() {
        Book book = books.createAndExtract(BookData.validBook());

        given(RequestSpecs.xml())
                .when()
                .get(BooksClient.BOOK, book.id())
                .then()
                .statusCode(200)
                .contentType(ContentType.XML)
                .body("book.id", equalTo(String.valueOf(book.id())))
                .body("book.title", equalTo(book.title()))
                .body("book.publishedYear.toInteger()", equalTo(book.publishedYear()))
                .body("book.tags.tag", contains(book.tags().toArray()))
                .body(hasXPath("/book/author", equalTo(book.author())))
                .body(hasXPath("/book/isbn[string-length(text()) = 13]"))
                .body(hasXPath("count(/book/tags/tag)", equalTo(String.valueOf(book.tags().size()))));
    }

    @Test
    @Story("XmlPath")
    @DisplayName("GPath over XML collections")
    void xmlCollections() {
        String author = BookData.uniqueAuthor();
        books.createAndExtract(BookData.validBook(author));
        books.createAndExtract(BookData.validBook(author));

        given(RequestSpecs.xml())
                .queryParam("author", author)
                .when()
                .get(BooksClient.BOOKS)
                .then()
                .statusCode(200)
                .rootPath("page")
                .body("totalElements", equalTo("2"))
                .body("content.book.size()", equalTo(2))
                .body("content.book.findAll { it.author == '%s' }.size()".formatted(author), equalTo(2))
                .body("content.book.collect { it.price.toBigDecimal() }.every { it > 0 }", equalTo(true));
    }

    @Test
    @Story("XmlPath")
    @DisplayName("Standalone XmlPath parsing of an extracted body")
    void standaloneXmlPath() {
        Book book = books.createAndExtract(BookData.validBook());

        String xml = given(RequestSpecs.xml())
                .when()
                .get(BooksClient.BOOK, book.id())
                .then()
                .extract().asString();

        XmlPath path = new XmlPath(xml).setRootPath("book");
        assertThat(path.getString("title")).isEqualTo(book.title());
        assertThat(path.getInt("publishedYear")).isEqualTo(book.publishedYear());
        assertThat(path.getList("tags.tag", String.class)).containsExactlyElementsOf(book.tags());
    }

    @Test
    @Story("XML request body")
    @DisplayName("POST an XML body and receive JSON back")
    void acceptsXmlRequestBody() {
        String xml = """
                <book>
                  <title>XML in Action</title>
                  <author>%s</author>
                  <isbn>%s</isbn>
                  <publishedYear>2001</publishedYear>
                  <price>12.50</price>
                  <genre>SCIENCE</genre>
                </book>
                """.formatted(BookData.uniqueAuthor(), BookData.isbn13());

        given(RequestSpecs.plain())
                .contentType(ContentType.XML)
                .accept(ContentType.JSON)
                .body(xml)
                .when()
                .post(BooksClient.BOOKS)
                .then()
                .statusCode(201)
                .contentType(ContentType.JSON)
                .body("title", equalTo("XML in Action"))
                .body("genre", equalTo("SCIENCE"))
                .body("price", equalTo(12.5));
    }
}
