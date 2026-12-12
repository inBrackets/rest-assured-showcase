package org.example.apitests.request;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.startsWith;

import java.util.LinkedHashMap;
import java.util.Map;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.http.Cookie;
import io.restassured.http.Header;
import io.restassured.http.Headers;
import io.restassured.http.Method;
import io.restassured.path.json.JsonPath;
import io.restassured.specification.QueryableRequestSpecification;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.SpecificationQuerier;
import org.example.apitests.framework.client.Endpoints;
import org.example.apitests.framework.allure.AllureLabels;
import org.example.apitests.framework.data.TestResources;
import org.example.apitests.framework.extension.ApiTest;
import org.example.apitests.framework.model.EchoResponse;
import org.example.apitests.framework.spec.RequestSpecs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Uses the echo endpoint to prove exactly what REST Assured puts on the wire.
 */
@ApiTest
@Epic(AllureLabels.EPIC_REQUESTS)
@Feature("Request specification")
@Owner(AllureLabels.OWNER)
@Severity(SeverityLevel.NORMAL)
@DisplayName("Request building - params, headers, cookies, bodies, specs")
class RequestSpecificationTest {


    @Test
    @Story("Path parameters")
    @DisplayName("Named path parameters")
    void namedPathParameters() {
        given(RequestSpecs.plain())
                .pathParam("resource", "books")
                .pathParam("id", 7)
                .when()
                .get(Endpoints.ECHO + "/{resource}/{id}")
                .then()
                .statusCode(200)
                .body("path", equalTo("/api/echo/books/7"));
    }

    @Test
    @Story("Path parameters")
    @DisplayName("Unnamed (positional) and map based path parameters")
    void unnamedAndMapPathParameters() {
        given(RequestSpecs.plain())
                .when()
                .get(Endpoints.ECHO + "/{first}/{second}", "a", "b")
                .then()
                .body("path", equalTo("/api/echo/a/b"));

        given(RequestSpecs.plain())
                .pathParams(Map.of("first", "x", "second", "y"))
                .when()
                .get(Endpoints.ECHO + "/{first}/{second}")
                .then()
                .body("path", equalTo("/api/echo/x/y"));
    }

    @Test
    @Story("Query parameters")
    @DisplayName("Single, multi-value and encoded query parameters")
    void queryParameters() {
        given(RequestSpecs.plain())
                .queryParam("q", "rest assured")
                .queryParam("tag", "java", "testing")
                .queryParams(Map.of("page", 1))
                .when()
                .get(Endpoints.ECHO)
                .then()
                .body("parameters.q[0]", equalTo("rest assured"))
                .body("parameters.tag", contains("java", "testing"))
                .body("parameters.page[0]", equalTo("1"));
    }

    @Test
    @Story("Query parameters")
    @DisplayName("urlEncodingEnabled(false) sends pre-encoded values untouched")
    void preEncodedQueryParameters() {
        given(RequestSpecs.plain())
                .urlEncodingEnabled(false)
                .queryParam("q", "a%20b")
                .when()
                .get(Endpoints.ECHO)
                .then()
                .body("query", equalTo("q=a%20b"))
                .body("parameters.q[0]", equalTo("a b"));
    }

    @Test
    @Story("Form parameters")
    @DisplayName("Form parameters are sent url-encoded")
    void formParameters() {
        given(RequestSpecs.plain())
                .formParam("username", "neo")
                .formParams(Map.of("role", "the one"))
                .when()
                .post(Endpoints.ECHO)
                .then()
                .body("headers.'content-type'", startsWith("application/x-www-form-urlencoded"))
                .body("parameters.username[0]", equalTo("neo"))
                .body("parameters.role[0]", equalTo("the one"));
    }

    @Test
    @Story("Headers")
    @DisplayName("Headers via name/value, multi-value, Header, Headers and map")
    void headers() {
        given(RequestSpecs.plain())
                .header("X-Single", "one")
                .header("X-Multi", "a", "b")
                .header(new Header("X-Object", "object"))
                .headers(new Headers(new Header("X-Headers-1", "h1"), new Header("X-Headers-2", "h2")))
                .headers(Map.of("X-Map", "map"))
                .accept(ContentType.JSON)
                .when()
                .get(Endpoints.ECHO)
                .then()
                .body("headers.'x-single'", equalTo("one"))
                .body("headers.'x-multi'", equalTo("a, b"))
                .body("headers.'x-object'", equalTo("object"))
                .body("headers.'x-headers-1'", equalTo("h1"))
                .body("headers.'x-headers-2'", equalTo("h2"))
                .body("headers.'x-map'", equalTo("map"))
                .body("headers.accept", containsString("application/json"));
    }

    @Test
    @Story("Cookies")
    @DisplayName("Cookies via name/value, Cookie builder and map")
    void cookies() {
        Cookie detailed = new Cookie.Builder("theme", "dark").setPath("/api").build();

        given(RequestSpecs.plain())
                .cookie("flavour", "chocolate")
                .cookie(detailed)
                .cookies(Map.of("lang", "en"))
                .when()
                .get(Endpoints.ECHO)
                .then()
                .body("cookies.flavour", equalTo("chocolate"))
                .body("cookies.theme", equalTo("dark"))
                .body("cookies.lang", equalTo("en"));
    }

    @Test
    @Story("Request body")
    @DisplayName("JSON body serialized from a Map, then parsed with standalone JsonPath")
    void jsonBodyFromMap() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("name", "neo");
        payload.put("level", 99);
        payload.put("skills", new String[]{"kung-fu", "flying"});

        EchoResponse echo = given(RequestSpecs.json())
                .body(payload)
                .when()
                .post(Endpoints.ECHO)
                .then()
                .statusCode(200)
                .extract().as(EchoResponse.class);

        JsonPath sent = JsonPath.from(echo.body());
        assertThat(sent.getString("name")).isEqualTo("neo");
        assertThat(sent.getInt("level")).isEqualTo(99);
        assertThat(sent.getList("skills", String.class)).containsExactly("kung-fu", "flying");
    }

    @Test
    @Story("Request body")
    @DisplayName("Body from a File and from a raw String")
    void bodyFromFileAndString() {
        given(RequestSpecs.json())
                .body(TestResources.file("payloads/echo-payload.json"))
                .when()
                .put(Endpoints.ECHO)
                .then()
                .body("body", containsString("\"source\": \"file\""));

        given(RequestSpecs.plain())
                .contentType(ContentType.TEXT)
                .body("raw text body")
                .when()
                .put(Endpoints.ECHO)
                .then()
                .body("body", equalTo("raw text body"));
    }

    @ParameterizedTest(name = "HTTP {0}")
    @EnumSource(value = Method.class, names = {"GET", "POST", "PUT", "PATCH", "DELETE"})
    @Story("HTTP methods")
    void httpMethods(Method method) {
        given(RequestSpecs.plain())
                .when()
                .request(method, Endpoints.ECHO)
                .then()
                .statusCode(200)
                .body("method", equalTo(method.name()));
    }

    @Test
    @Story("HTTP methods")
    @DisplayName("HEAD returns headers but no body")
    void headRequest() {
        String body = given(RequestSpecs.plain())
                .when()
                .head(Endpoints.ECHO)
                .then()
                .statusCode(200)
                .extract().asString();

        assertThat(body).isEmpty();
    }

    @Test
    @Story("Specification reuse")
    @DisplayName("RequestSpecBuilder merges multiple specifications")
    void mergesSpecifications() {
        RequestSpecification tenant = new RequestSpecBuilder()
                .addHeader("X-Tenant", "acme")
                .addQueryParam("region", "eu")
                .build();

        RequestSpecification merged = new RequestSpecBuilder()
                .addRequestSpecification(RequestSpecs.json())
                .addRequestSpecification(tenant)
                .addQueryParam("debug", true)
                .build();

        given(merged)
                .when()
                .get(Endpoints.ECHO)
                .then()
                .body("headers.'x-tenant'", equalTo("acme"))
                .body("parameters.region[0]", equalTo("eu"))
                .body("parameters.debug[0]", equalTo("true"));
    }

    @Test
    @Story("Specification reuse")
    @DisplayName("SpecificationQuerier inspects a spec without sending a request")
    void queriesSpecification() {
        RequestSpecification spec = new RequestSpecBuilder()
                .addRequestSpecification(RequestSpecs.json())
                .addHeader("X-Tenant", "acme")
                .setBasePath("/api/books")
                .build();

        QueryableRequestSpecification queryable = SpecificationQuerier.query(spec);

        assertThat(queryable.getBasePath()).isEqualTo("/api/books");
        assertThat(queryable.getHeaders().getValue("X-Tenant")).isEqualTo("acme");
        assertThat(queryable.getContentType()).startsWith("application/json");
        assertThat(queryable.getDefinedFilters()).isNotEmpty();
    }
}
