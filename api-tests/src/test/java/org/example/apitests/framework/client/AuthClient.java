package org.example.apitests.framework.client;

import static io.restassured.RestAssured.given;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.example.apitests.framework.config.TestConfig.Credentials;
import org.example.apitests.framework.model.TokenResponse;
import org.example.apitests.framework.spec.RequestSpecs;
import org.example.apitests.framework.spec.ResponseSpecs;

public final class AuthClient {

    public static final String TOKEN = "/api/auth/token";
    private static final String PASSWORD_GRANT = "password";

    @Step("Request token for {credentials.username}")
    public Response requestToken(Credentials credentials) {
        return requestToken(PASSWORD_GRANT, credentials);
    }

    @Step("Request {grantType} token for {credentials.username}")
    public Response requestToken(String grantType, Credentials credentials) {
        return given(RequestSpecs.plain())
                .formParam("grant_type", grantType)
                .formParam("username", credentials.username())
                .formParam("password", credentials.password())
                .when()
                .post(TOKEN);
    }

    @Step("Obtain access token for {credentials.username}")
    public String accessToken(Credentials credentials) {
        return requestToken(credentials)
                .then().spec(ResponseSpecs.json(200))
                .extract().as(TokenResponse.class)
                .accessToken();
    }
}
