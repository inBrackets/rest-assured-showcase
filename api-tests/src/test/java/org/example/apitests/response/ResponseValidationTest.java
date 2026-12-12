package org.example.apitests.response;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasEntry;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.startsWith;

import java.util.concurrent.TimeUnit;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.http.ContentType;
import io.restassured.path.xml.XmlPath;
import io.restassured.response.Response;
import org.example.apitests.framework.client.Endpoints;
import org.example.apitests.framework.allure.AllureLabels;
import org.example.apitests.framework.extension.ApiTest;
import org.example.apitests.framework.spec.RequestSpecs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ApiTest
@Epic(AllureLabels.EPIC_RESPONSES)
@Feature("Response validation")
@Owner(AllureLabels.OWNER)
@Severity(SeverityLevel.NORMAL)
@DisplayName("Response validation - status, headers, timing, bodies")
class ResponseValidationTest {

    @Test
    @Tag("smoke")
    @Story("Status & content type")
    @DisplayName("Status code, status line, content type and plain text body")
    void plainTextResponse() {
        given(RequestSpecs.plain())
                .when()
                .get(Endpoints.PING)
                .then()
                .assertThat()
                .statusCode(200)
                .statusLine(containsString("200"))
                .contentType(ContentType.TEXT)
                .body(equalTo("pong"));
    }

    @ParameterizedTest(name = "status {0}")
    @ValueSource(ints = {200, 201, 202, 400, 401, 403, 404, 409, 418, 500, 503})
    @Story("Status & content type")
    void arbitraryStatusCodes(int code) {
        given(RequestSpecs.plain())
                .when()
                .get(Endpoints.STATUS, code)
                .then()
                .statusCode(code)
                .body("code", equalTo(code));
    }

    @Test
    @Story("Status & content type")
    @DisplayName("204 No Content has an empty body")
    void noContent() {
        given(RequestSpecs.plain())
                .when()
                .get(Endpoints.STATUS, 204)
                .then()
                .statusCode(204)
                .body(emptyOrNullString());
    }

    @Test
    @Story("Headers")
    @DisplayName("Single and multi-value response headers")
    void responseHeaders() {
        Response response = given(RequestSpecs.plain())
                .queryParam("X-Trace", "abc-123")
                .queryParam("X-Multi", "one", "two")
                .when()
                .get(Endpoints.RESPONSE_HEADERS);

        response.then()
                .statusCode(200)
                .header("X-Trace", "abc-123")
                .headers("X-Trace", startsWith("abc"),
                        "Content-Type", containsString("json"));

        assertThat(response.headers().getValues("X-Multi")).containsExactly("one", "two");
        assertThat(response.headers().hasHeaderWithName("x-trace")).isTrue();
    }

    @Test
    @Story("Timing")
    @DisplayName("Response time matchers")
    void responseTime() {
        given(RequestSpecs.plain())
                .queryParam("ms", 300)
                .when()
                .get(Endpoints.DELAY)
                .then()
                .statusCode(200)
                .time(greaterThanOrEqualTo(300L), TimeUnit.MILLISECONDS)
                .time(lessThan(5L), TimeUnit.SECONDS);
    }

    @Test
    @Story("Body")
    @DisplayName("Several path/matcher pairs in a single body() call")
    void multipleExpectationsInOneCall() {
        given(RequestSpecs.plain())
                .when()
                .get(Endpoints.STATUS, 418)
                .then()
                .statusCode(418)
                .body("code", equalTo(418),
                        "reason", equalTo("I'm a teapot"))
                .body("$", hasEntry("reason", "I'm a teapot"));
    }

    @Test
    @Story("Extraction")
    @DisplayName("Extract the full Response and assert with AssertJ")
    void extractResponse() {
        Response response = given(RequestSpecs.plain())
                .when()
                .get(Endpoints.STATUS, 202)
                .then()
                .extract().response();

        assertThat(response.statusCode()).isEqualTo(202);
        assertThat(response.contentType()).startsWith("application/json");
        assertThat(response.<String>path("reason")).isEqualTo("Accepted");
        assertThat(response.jsonPath().getInt("code")).isEqualTo(202);
        assertThat(response.getTimeIn(TimeUnit.MILLISECONDS)).isNotNegative();
    }

    @Test
    @Story("HTML")
    @DisplayName("HTML responses are queryable with GPath and HtmlPath")
    void htmlResponse() {
        XmlPath html = given(RequestSpecs.plain())
                .when()
                .get(Endpoints.HTML)
                .then()
                .statusCode(200)
                .contentType(ContentType.HTML)
                .body("html.head.title", equalTo("Demo API"))
                .body("html.body.ul.li.size()", equalTo(3))
                .extract().htmlPath();

        assertThat(html.getString("html.body.h1")).isEqualTo("Endpoints");
        assertThat(html.getList("html.body.ul.li", String.class)).containsExactly("books", "files", "session");
    }
}
