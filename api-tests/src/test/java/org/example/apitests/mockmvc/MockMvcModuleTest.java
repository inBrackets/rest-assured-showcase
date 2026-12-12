package org.example.apitests.mockmvc;

import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.hamcrest.Matchers.equalTo;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.http.ContentType;
import org.example.apitests.framework.client.Endpoints;
import org.example.apitests.framework.allure.AllureLabels;
import org.example.demoapi.utility.UtilityController;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * REST Assured's spring-mock-mvc module: the same DSL, but no HTTP server - the controller is
 * invoked through Spring's MockMvc. Useful for fast controller-level tests.
 */
@Tag("in-process")
@Epic(AllureLabels.EPIC_LIBRARY)
@Feature("Spring MockMvc module")
@Owner(AllureLabels.OWNER)
@Severity(SeverityLevel.NORMAL)
@DisplayName("RestAssuredMockMvc - controller tests without a server")
class MockMvcModuleTest {

    private final UtilityController controller = new UtilityController();

    @Test
    @Story("Standalone setup")
    @DisplayName("Plain text endpoint")
    void ping() {
        given()
                .standaloneSetup(controller)
                .when()
                .get(Endpoints.PING)
                .then()
                .statusCode(200)
                .contentType(ContentType.TEXT)
                .body(equalTo("pong"));
    }

    @Test
    @Story("Standalone setup")
    @DisplayName("JSON endpoint with path variable")
    void statusEndpoint() {
        given()
                .standaloneSetup(controller)
                .accept(ContentType.JSON)
                .when()
                .get(Endpoints.STATUS, 418)
                .then()
                .statusCode(418)
                .body("code", equalTo(418))
                .body("reason", equalTo("I'm a teapot"));
    }

    @Test
    @Story("Standalone setup")
    @DisplayName("Exceptions are resolved to HTTP status codes")
    void invalidStatusCode() {
        given()
                .standaloneSetup(controller)
                .when()
                .get(Endpoints.STATUS, 99)
                .then()
                .statusCode(400);
    }
}
