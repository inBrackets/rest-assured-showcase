package org.example.apitests.syntax;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.with;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.RestAssured;
import io.restassured.http.Method;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import org.example.apitests.framework.allure.AllureLabels;
import org.example.apitests.framework.config.ApiEnvironment;
import org.example.apitests.framework.extension.ApiTest;
import org.example.apitests.framework.spec.RequestSpecs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The same request written in each DSL style REST Assured offers.
 */
@ApiTest
@Epic(AllureLabels.EPIC_LIBRARY)
@Feature("DSL styles")
@Owner(AllureLabels.OWNER)
@Severity(SeverityLevel.MINOR)
@DisplayName("DSL styles")
class SyntaxStylesTest {

    private static final String PING = "/api/ping";

    @Test
    @Story("BDD")
    @DisplayName("given / when / then with syntactic sugar")
    void bddStyle() {
        given()
                .spec(RequestSpecs.plain())
                .when()
                .get(PING)
                .then()
                .assertThat()
                .statusCode(200)
                .and()
                .body(equalTo("pong"));
    }

    @Test
    @Story("Aliases")
    @DisplayName("with() is an alias for given()")
    void withAlias() {
        with().spec(RequestSpecs.plain()).get(PING).then().statusCode(200);
    }

    @Test
    @Story("Legacy")
    @DisplayName("Legacy expect() style - expectations before the request")
    void legacyExpectStyle() {
        given(RequestSpecs.plain())
                .expect()
                .statusCode(200)
                .body(equalTo("pong"))
                .when()
                .get(PING);
    }

    @Test
    @Story("Generic request")
    @DisplayName("request(Method, path)")
    void genericRequest() {
        given(RequestSpecs.plain()).request(Method.GET, PING).then().statusCode(200);
    }

    @Test
    @Story("Static API")
    @DisplayName("Static RestAssured.get(URI) - no specification at all")
    void staticGet() {
        RestAssured.get(ApiEnvironment.current().baseUri().resolve(PING))
                .then()
                .statusCode(200);
    }

    @Test
    @Story("Extraction")
    @DisplayName("Extract and assert with AssertJ instead of Hamcrest")
    void extractThenAssert() {
        ExtractableResponse<Response> response = given(RequestSpecs.plain())
                .when()
                .get(PING)
                .then()
                .extract();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.asString()).isEqualTo("pong");
        assertThat(response.contentType()).startsWith("text/plain");
    }
}
