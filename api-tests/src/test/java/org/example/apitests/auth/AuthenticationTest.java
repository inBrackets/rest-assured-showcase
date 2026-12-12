package org.example.apitests.auth;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.preemptive;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.matchesPattern;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import org.example.apitests.framework.allure.AllureLabels;
import org.example.apitests.framework.client.AuthClient;
import org.example.apitests.framework.config.TestConfig;
import org.example.apitests.framework.config.TestConfig.Credentials;
import org.example.apitests.framework.extension.ApiTest;
import org.example.apitests.framework.spec.RequestSpecs;
import org.example.apitests.framework.spec.ResponseSpecs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ApiTest
@Tag("security")
@Epic(AllureLabels.EPIC_SECURITY)
@Feature("Authentication")
@Owner(AllureLabels.OWNER)
@DisplayName("Authentication - Basic and OAuth2 bearer tokens")
class AuthenticationTest {

    private static final String ADMIN_STATS = "/api/admin/stats";
    private static final String ME = "/api/me";
    private static final String UUID_PATTERN = "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$";

    private final Credentials admin = TestConfig.adminCredentials();
    private final Credentials user = TestConfig.userCredentials();

    @Nested
    @DisplayName("HTTP Basic")
    class BasicAuth {

        @Test
        @Tag("smoke")
        @Story("Basic auth")
        @Severity(SeverityLevel.BLOCKER)
        @DisplayName("Preemptive basic auth sends credentials with the first request")
        void preemptiveBasic() {
            given(RequestSpecs.plain())
                    .auth().preemptive().basic(admin.username(), admin.password())
                    .when()
                    .get(ADMIN_STATS)
                    .then()
                    .statusCode(200)
                    .body("totalBooks", greaterThanOrEqualTo(0));
        }

        @Test
        @Story("Basic auth")
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Challenged basic auth answers the server's WWW-Authenticate challenge")
        void challengedBasic() {
            given(RequestSpecs.plain())
                    .auth().basic(admin.username(), admin.password())
                    .when()
                    .get(ADMIN_STATS)
                    .then()
                    .statusCode(200);
        }

        @Test
        @Story("Basic auth")
        @Severity(SeverityLevel.NORMAL)
        @DisplayName("Auth scheme configured once on a RequestSpecBuilder")
        void authOnSpecification() {
            RequestSpecification adminSpec = new RequestSpecBuilder()
                    .addRequestSpecification(RequestSpecs.plain())
                    .setAuth(preemptive().basic(admin.username(), admin.password()))
                    .build();

            given(adminSpec).when().get(ADMIN_STATS).then().statusCode(200);
            given(adminSpec).when().get(ME).then().body("username", equalTo(admin.username()));
        }

        @Test
        @Story("Basic auth")
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Missing credentials return 401 with a Basic challenge")
        void missingCredentials() {
            given(RequestSpecs.plain())
                    .when()
                    .get(ADMIN_STATS)
                    .then()
                    .statusCode(401)
                    .header("WWW-Authenticate", containsString("Basic realm=\"demo-api\""));
        }

        @ParameterizedTest(name = "{0} / {1} -> 401")
        @CsvSource({
                "admin, wrong-password",
                "nobody, admin-secret",
                "'', ''"
        })
        @Story("Basic auth")
        @Severity(SeverityLevel.CRITICAL)
        void wrongCredentials(String username, String password) {
            given(RequestSpecs.plain())
                    .auth().preemptive().basic(username, password)
                    .when()
                    .get(ADMIN_STATS)
                    .then()
                    .statusCode(401);
        }

        @Test
        @Story("Authorization")
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Authenticated user without ADMIN role gets 403")
        void insufficientRole() {
            given(RequestSpecs.plain())
                    .auth().preemptive().basic(user.username(), user.password())
                    .when()
                    .get(ADMIN_STATS)
                    .then()
                    .statusCode(403);
        }
    }

    @Nested
    @DisplayName("OAuth2 bearer token")
    class BearerToken {

        private final AuthClient auth = new AuthClient();

        @Test
        @Story("Token endpoint")
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Password grant returns an OAuth2 style token response")
        void tokenEndpointContract() {
            auth.requestToken(user)
                    .then()
                    .spec(ResponseSpecs.json(200))
                    .body("token_type", equalTo("Bearer"))
                    .body("access_token", matchesPattern(UUID_PATTERN))
                    .body("expires_in", equalTo(3600));
        }

        @Test
        @Tag("smoke")
        @Story("Bearer auth")
        @Severity(SeverityLevel.BLOCKER)
        @DisplayName("auth().oauth2(token) authenticates the request")
        void oauth2Bearer() {
            String token = auth.accessToken(user);

            given(RequestSpecs.plain())
                    .auth().oauth2(token)
                    .when()
                    .get(ME)
                    .then()
                    .statusCode(200)
                    .body("username", equalTo(user.username()))
                    .body("roles", contains("ROLE_USER"));
        }

        @Test
        @Story("Bearer auth")
        @Severity(SeverityLevel.NORMAL)
        @DisplayName("Admin token carries both roles")
        void adminTokenRoles() {
            given(RequestSpecs.plain())
                    .auth().oauth2(auth.accessToken(admin))
                    .when()
                    .get(ME)
                    .then()
                    .body("roles", contains("ROLE_ADMIN", "ROLE_USER"));
        }

        @Test
        @Story("Bearer auth")
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Unknown token is rejected")
        void invalidToken() {
            given(RequestSpecs.plain())
                    .auth().oauth2("not-a-real-token")
                    .when()
                    .get(ME)
                    .then()
                    .statusCode(401);
        }

        @Test
        @Story("Token endpoint")
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Bad credentials on token endpoint return 401 problem")
        void badCredentials() {
            auth.requestToken(new Credentials(user.username(), "wrong"))
                    .then()
                    .spec(ResponseSpecs.problem(401))
                    .body("title", equalTo("Invalid credentials"));
        }

        @Test
        @Story("Token endpoint")
        @Severity(SeverityLevel.MINOR)
        @DisplayName("Unsupported grant type returns 400 problem")
        void unsupportedGrantType() {
            given(RequestSpecs.plain())
                    .formParam("grant_type", "client_credentials")
                    .formParam("username", user.username())
                    .formParam("password", user.password())
                    .when()
                    .post(AuthClient.TOKEN)
                    .then()
                    .spec(ResponseSpecs.problem(400))
                    .body("detail", containsString("client_credentials"));
        }
    }
}
