package org.example.apitests.framework.spec;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.startsWith;

import java.util.concurrent.TimeUnit;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.ResponseSpecification;

/**
 * Reusable response expectations.
 */
public final class ResponseSpecs {

    private static final long MAX_RESPONSE_TIME_SECONDS = 5;

    private ResponseSpecs() {
    }

    public static ResponseSpecification json(int statusCode) {
        return new ResponseSpecBuilder()
                .expectStatusCode(statusCode)
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(MAX_RESPONSE_TIME_SECONDS), TimeUnit.SECONDS)
                .build();
    }

    /** RFC 9457 problem details response. */
    public static ResponseSpecification problem(int statusCode) {
        return new ResponseSpecBuilder()
                .expectStatusCode(statusCode)
                .expectHeader("Content-Type", startsWith("application/problem+json"))
                .expectBody("status", equalTo(statusCode))
                .build();
    }
}
