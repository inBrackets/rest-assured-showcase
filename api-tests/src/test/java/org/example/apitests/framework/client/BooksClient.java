package org.example.apitests.framework.client;

import static io.restassured.RestAssured.given;

import java.util.Map;
import java.util.function.Supplier;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.example.apitests.framework.model.Book;
import org.example.apitests.framework.model.BookRequest;
import org.example.apitests.framework.spec.RequestSpecs;
import org.example.apitests.framework.spec.ResponseSpecs;

/**
 * Service object for {@code /api/books}. Returns raw {@link Response}s so tests own the assertions;
 * the {@code *AndExtract} helpers are for arranging test data.
 * <p>
 * The specification is resolved lazily so the client can be created as a field even in
 * {@code PER_CLASS} test instances, which are constructed before the API is started.
 */
public final class BooksClient {

    public static final String BOOKS = "/api/books";
    public static final String BOOK = BOOKS + "/{id}";

    private final Supplier<RequestSpecification> spec;

    public BooksClient() {
        this(RequestSpecs::json);
    }

    public BooksClient(Supplier<RequestSpecification> spec) {
        this.spec = spec;
    }

    @Step("Create book")
    public Response create(BookRequest request) {
        return given(spec.get()).body(request).when().post(BOOKS);
    }

    @Step("Create book and extract it")
    public Book createAndExtract(BookRequest request) {
        return create(request).then().spec(ResponseSpecs.json(201)).extract().as(Book.class);
    }

    @Step("Get book {id}")
    public Response get(long id) {
        return given(spec.get()).when().get(BOOK, id);
    }

    @Step("Search books with {query}")
    public Response search(Map<String, ?> query) {
        return given(spec.get()).queryParams(query).when().get(BOOKS);
    }

    @Step("Replace book {id}")
    public Response replace(long id, BookRequest request) {
        return given(spec.get()).body(request).when().put(BOOK, id);
    }

    @Step("Patch book {id} with {changes}")
    public Response patch(long id, Map<String, ?> changes) {
        return given(spec.get()).body(changes).when().patch(BOOK, id);
    }

    @Step("Delete book {id}")
    public Response delete(long id) {
        return given(spec.get()).when().delete(BOOK, id);
    }
}
