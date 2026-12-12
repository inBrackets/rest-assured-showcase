package org.example.apitests.config;

import static io.restassured.RestAssured.given;
import static io.restassured.config.HttpClientConfig.httpClientConfig;
import static io.restassured.config.LogConfig.logConfig;
import static io.restassured.config.RedirectConfig.redirectConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.matchesPattern;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.builder.ResponseBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.Filter;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.ResponseSpecification;
import org.example.apitests.framework.allure.AllureLabels;
import org.example.apitests.framework.extension.ApiTest;
import org.example.apitests.framework.filter.CorrelationIdFilter;
import org.example.apitests.framework.spec.RequestSpecs;
import org.example.apitests.framework.spec.RestAssuredConfigs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@ApiTest
@Epic(AllureLabels.EPIC_LIBRARY)
@Feature("Filters & configuration")
@Owner(AllureLabels.OWNER)
@Severity(SeverityLevel.NORMAL)
@DisplayName("Filters, logging, redirects, timeouts and reusable response specs")
class FiltersAndConfigTest {

    private static final String ECHO = "/api/echo";
    private static final String UUID_PATTERN = "^[0-9a-f-]{36}$";

    @Test
    @Story("Filters")
    @DisplayName("A lambda filter can modify the outgoing request")
    void filterModifiesRequest() {
        Filter addTenant = (request, response, context) -> {
            request.header("X-Tenant", "acme");
            return context.next(request, response);
        };

        given(RequestSpecs.plain())
                .filter(addTenant)
                .when()
                .get(ECHO)
                .then()
                .body("headers.'x-tenant'", equalTo("acme"));
    }

    @Test
    @Story("Filters")
    @DisplayName("The shared spec adds a correlation id to every request")
    void correlationIdFilter() {
        given(RequestSpecs.plain())
                .when()
                .get(ECHO)
                .then()
                .body("headers.'x-correlation-id'", matchesPattern(UUID_PATTERN));
    }

    @Test
    @Story("Filters")
    @DisplayName("A filter can observe and replace the response")
    void filterReplacesResponse() {
        AtomicInteger observedStatus = new AtomicInteger();
        Filter stubbingFilter = (request, response, context) -> {
            Response real = context.next(request, response);
            observedStatus.set(real.statusCode());
            return new ResponseBuilder()
                    .clone(real)
                    .setContentType(ContentType.JSON)
                    .setBody("{\"patched\": true}")
                    .build();
        };

        given(RequestSpecs.plain())
                .filter(stubbingFilter)
                .when()
                .get("/api/ping")
                .then()
                .body("patched", is(true));

        assertThat(observedStatus).hasValue(200);
    }

    @Test
    @Tag("security")
    @Story("Logging")
    @DisplayName("Request logging masks blacklisted headers")
    void loggingMasksSecrets() {
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream stream = new PrintStream(captured, true, StandardCharsets.UTF_8);

        given(RequestSpecs.plain())
                .config(RestAssuredConfigs.defaultConfig()
                        .logConfig(logConfig().defaultStream(stream).blacklistHeader("Authorization")))
                .header("Authorization", "Bearer super-secret-token")
                .header(CorrelationIdFilter.HEADER, "visible-in-log")
                .log().headers()
                .when()
                .get(ECHO)
                .then()
                .statusCode(200);

        String log = captured.toString(StandardCharsets.UTF_8);
        assertThat(log)
                .contains("visible-in-log")
                .contains("BLACKLISTED")
                .doesNotContain("super-secret-token");
    }

    @Test
    @Story("Redirects")
    @DisplayName("Redirects are followed by default")
    void redirectsFollowedByDefault() {
        given(RequestSpecs.plain())
                .queryParam("to", "/api/ping")
                .when()
                .get("/api/redirect")
                .then()
                .statusCode(200)
                .body(equalTo("pong"));
    }

    @Test
    @Story("Redirects")
    @DisplayName("redirects().follow(false) and RedirectConfig expose the 302 itself")
    void redirectsNotFollowed() {
        given(RequestSpecs.plain())
                .redirects().follow(false)
                .queryParam("to", "/api/ping")
                .when()
                .get("/api/redirect")
                .then()
                .statusCode(302)
                .header("Location", endsWith("/api/ping"));

        given(RequestSpecs.plain())
                .config(RestAssuredConfigs.defaultConfig().redirect(redirectConfig().followRedirects(false)))
                .when()
                .get("/api/redirect")
                .then()
                .statusCode(302);
    }

    @Test
    @Tag("security")
    @Story("Redirects")
    @DisplayName("Absolute redirect targets are rejected (no open redirect)")
    void openRedirectRejected() {
        given(RequestSpecs.plain())
                .redirects().follow(false)
                .queryParam("to", "https://evil.example.com")
                .when()
                .get("/api/redirect")
                .then()
                .statusCode(400);
    }

    @Test
    @Tag("slow")
    @Story("Timeouts")
    @DisplayName("HttpClientConfig socket timeout aborts slow responses")
    void socketTimeout() {
        var shortTimeout = RestAssuredConfigs.defaultConfig()
                .httpClient(httpClientConfig().setParam("http.socket.timeout", 300));

        assertThatThrownBy(() -> given(RequestSpecs.plain())
                .config(shortTimeout)
                .queryParam("ms", 2_000)
                .when()
                .get("/api/delay"))
                .isInstanceOf(SocketTimeoutException.class);
    }

    @Test
    @Story("Response specifications")
    @DisplayName("ResponseSpecBuilder bundles reusable expectations")
    void reusableResponseSpecification() {
        ResponseSpecification teapot = new ResponseSpecBuilder()
                .expectStatusCode(418)
                .expectContentType(ContentType.JSON)
                .expectBody("reason", equalTo("I'm a teapot"))
                .expectResponseTime(lessThan(5L), TimeUnit.SECONDS)
                .build();

        given(RequestSpecs.plain())
                .when()
                .get("/api/status/{code}", 418)
                .then()
                .spec(teapot);
    }
}
