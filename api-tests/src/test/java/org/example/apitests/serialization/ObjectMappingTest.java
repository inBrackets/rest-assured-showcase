package org.example.apitests.serialization;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.instanceOf;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.common.mapper.TypeRef;
import io.restassured.config.JsonConfig;
import io.restassured.mapper.ObjectMapper;
import io.restassured.mapper.ObjectMapperDeserializationContext;
import io.restassured.mapper.ObjectMapperSerializationContext;
import io.restassured.mapper.ObjectMapperType;
import io.restassured.path.json.JsonPath;
import io.restassured.path.json.config.JsonPathConfig;
import org.example.apitests.framework.allure.AllureLabels;
import org.example.apitests.framework.client.BooksClient;
import org.example.apitests.framework.data.BookData;
import org.example.apitests.framework.extension.ApiTest;
import org.example.apitests.framework.model.Book;
import org.example.apitests.framework.model.BookPage;
import org.example.apitests.framework.model.BookRequest;
import org.example.apitests.framework.spec.RequestSpecs;
import org.example.apitests.framework.spec.RestAssuredConfigs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@ApiTest
@Epic(AllureLabels.EPIC_LIBRARY)
@Feature("Object mapping")
@Owner(AllureLabels.OWNER)
@Severity(SeverityLevel.NORMAL)
@DisplayName("Serialization and deserialization")
class ObjectMappingTest {

    private final BooksClient books = new BooksClient();

    @Test
    @Story("Serialization")
    @DisplayName("Serialize a Map body, deserialize into a record")
    void mapToRecord() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("title", "Map Based");
        body.put("author", BookData.uniqueAuthor());
        body.put("isbn", BookData.isbn13());
        body.put("publishedYear", 2010);
        body.put("price", 15.5);
        body.put("genre", "HISTORY");

        Book book = given(RequestSpecs.json())
                .body(body)
                .when()
                .post(BooksClient.BOOKS)
                .then()
                .statusCode(201)
                .extract().as(Book.class);

        assertThat(book.title()).isEqualTo("Map Based");
        assertThat(book.tags()).isEmpty();
    }

    @Test
    @Story("Deserialization")
    @DisplayName("Deserialize generic types with TypeRef and nested objects with jsonPath().getObject")
    void genericDeserialization() {
        String author = BookData.uniqueAuthor();
        Book created = books.createAndExtract(BookData.validBook(author));

        var extract = books.search(Map.of("author", author)).then().statusCode(200).extract();

        BookPage page = extract.as(BookPage.class);
        Map<String, Object> raw = extract.as(new TypeRef<>() {
        });
        JsonPath json = extract.jsonPath();
        List<Map<String, Object>> rawContent = json.getList("content");
        Book first = json.getObject("content[0]", Book.class);

        assertThat(page.content()).hasSize(1);
        assertThat(raw).containsEntry("totalElements", 1);
        assertThat(rawContent.getFirst()).containsEntry("title", created.title());
        assertThat(first.id()).isEqualTo(created.id());
    }

    @Test
    @Story("Number handling")
    @DisplayName("JsonConfig BIG_DECIMAL return type for exact money comparisons")
    void bigDecimalNumbers() {
        BookRequest request = BookData.validBook().withPrice(new BigDecimal("19.99"));
        Book created = books.createAndExtract(request);

        given(RequestSpecs.json())
                .config(RestAssuredConfigs.defaultConfig()
                        .jsonConfig(JsonConfig.jsonConfig()
                                .numberReturnType(JsonPathConfig.NumberReturnType.BIG_DECIMAL)))
                .when()
                .get(BooksClient.BOOK, created.id())
                .then()
                .body("price", instanceOf(BigDecimal.class))
                .body("price", comparesEqualTo(new BigDecimal("19.99")));
    }

    @Test
    @Story("Mapper selection")
    @DisplayName("Explicit ObjectMapperType per call")
    void explicitMapperType() {
        BookRequest request = BookData.validBook();

        Book book = given(RequestSpecs.json())
                .body(request, ObjectMapperType.JACKSON_2)
                .when()
                .post(BooksClient.BOOKS)
                .then()
                .statusCode(201)
                .extract().as(Book.class, ObjectMapperType.JACKSON_2);

        assertThat(book.isbn()).isEqualTo(request.isbn());
    }

    @Test
    @Story("Custom mapper")
    @DisplayName("Plug in a custom io.restassured.mapper.ObjectMapper")
    void customObjectMapper() {
        CountingMapper mapper = new CountingMapper();

        Book book = given(RequestSpecs.json())
                .body(BookData.validBook(), mapper)
                .when()
                .post(BooksClient.BOOKS)
                .then()
                .statusCode(201)
                .extract().as(Book.class, mapper);

        assertThat(book.id()).isPositive();
        assertThat(mapper.serializations).hasValue(1);
        assertThat(mapper.deserializations).hasValue(1);
    }

    /**
     * Delegates to the shared Jackson mapper and counts invocations.
     */
    private static final class CountingMapper implements ObjectMapper {

        private final AtomicInteger serializations = new AtomicInteger();
        private final AtomicInteger deserializations = new AtomicInteger();
        private final com.fasterxml.jackson.databind.ObjectMapper jackson = RestAssuredConfigs.objectMapper();

        @Override
        public Object serialize(ObjectMapperSerializationContext context) {
            serializations.incrementAndGet();
            try {
                return jackson.writeValueAsString(context.getObjectToSerialize());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        @Override
        public Object deserialize(ObjectMapperDeserializationContext context) {
            deserializations.incrementAndGet();
            try {
                return jackson.readValue(context.getDataToDeserialize().asString(), jackson.constructType(context.getType()));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }
}
