package org.example.apitests.session;

import static io.restassured.RestAssured.given;
import static io.restassured.matcher.RestAssuredMatchers.detailedCookie;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.example.apitests.framework.spec.RestAssuredConfigs.SESSION_COOKIE;
import static org.hamcrest.Matchers.notNullValue;

import java.util.Map;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.filter.session.SessionFilter;
import io.restassured.http.Cookie;
import io.restassured.response.ValidatableResponse;
import org.example.apitests.framework.allure.AllureLabels;
import org.example.apitests.framework.extension.ApiTest;
import org.example.apitests.framework.spec.RequestSpecs;
import org.example.apitests.framework.spec.ResponseSpecs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@ApiTest
@Epic(AllureLabels.EPIC_SECURITY)
@Feature("Cookies & sessions")
@Owner(AllureLabels.OWNER)
@Severity(SeverityLevel.CRITICAL)
@DisplayName("Cookies and session handling")
class CookieAndSessionTest {

    private static final String LOGIN = "/api/session/login";
    private static final String PROFILE = "/api/session/profile";
    private static final String LOGOUT = "/api/session/logout";

    @Test
    @Story("Cookie matchers")
    @DisplayName("Login sets a hardened session cookie (detailed cookie matcher)")
    void loginSetsSessionCookie() {
        login("trinity")
                .cookie(SESSION_COOKIE, notNullValue())
                .cookie(SESSION_COOKIE, detailedCookie()
                        .httpOnly(true)
                        .path("/api/session")
                        .maxAge(1800))
                .header("Set-Cookie", containsString("SameSite=Lax"));
    }

    @Test
    @Story("Manual cookie propagation")
    @DisplayName("Extract the cookie and send it back explicitly")
    void manualCookiePropagation() {
        var login = login("trinity").extract();
        String sessionId = login.cookie(SESSION_COOKIE);
        Cookie detailed = login.detailedCookie(SESSION_COOKIE);

        given(RequestSpecs.plain())
                .cookie(SESSION_COOKIE, sessionId)
                .when()
                .get(PROFILE)
                .then()
                .statusCode(200)
                .body("username", equalTo("trinity"))
                .body("visits", equalTo(1));

        assertThat(detailed.isHttpOnly()).isTrue();
        assertThat(detailed.getPath()).isEqualTo("/api/session");
    }

    @Test
    @Story("SessionFilter")
    @DisplayName("SessionFilter captures the session id and replays it automatically")
    void sessionFilter() {
        SessionFilter session = new SessionFilter();

        given(RequestSpecs.json())
                .filter(session)
                .body(Map.of("username", "morpheus"))
                .when()
                .post(LOGIN)
                .then()
                .statusCode(200);

        given(RequestSpecs.plain()).filter(session).when().get(PROFILE).then().body("visits", equalTo(1));
        given(RequestSpecs.plain()).filter(session).when().get(PROFILE).then().body("visits", equalTo(2));

        assertThat(session.hasSessionId()).isTrue();
        assertThat(session.getSessionId()).isNotBlank();
    }

    @Test
    @Story("SessionFilter")
    @DisplayName("sessionId() shortcut uses SessionConfig.sessionIdName")
    void sessionIdShortcut() {
        String sessionId = login("neo").extract().cookie(SESSION_COOKIE);

        given(RequestSpecs.plain())
                .sessionId(sessionId)
                .when()
                .get(PROFILE)
                .then()
                .statusCode(200)
                .body("username", equalTo("neo"));
    }

    @Test
    @Story("Logout")
    @DisplayName("Logout expires the cookie and invalidates the session")
    void logoutExpiresCookie() {
        String sessionId = login("neo").extract().cookie(SESSION_COOKIE);

        given(RequestSpecs.plain())
                .cookie(SESSION_COOKIE, sessionId)
                .when()
                .post(LOGOUT)
                .then()
                .statusCode(204)
                .cookie(SESSION_COOKIE, detailedCookie().maxAge(0));

        given(RequestSpecs.plain())
                .cookie(SESSION_COOKIE, sessionId)
                .when()
                .get(PROFILE)
                .then()
                .spec(ResponseSpecs.problem(401));
    }

    @Test
    @Story("Logout")
    @DisplayName("Profile without a cookie returns 401")
    void profileWithoutCookie() {
        given(RequestSpecs.plain())
                .when()
                .get(PROFILE)
                .then()
                .spec(ResponseSpecs.problem(401))
                .body("title", equalTo("Unauthenticated"));
    }

    private static ValidatableResponse login(String username) {
        return given(RequestSpecs.json())
                .body(Map.of("username", username))
                .when()
                .post(LOGIN)
                .then()
                .statusCode(200)
                .body("username", equalTo(username));
    }
}
