package org.example.apitests.framework.spec;

import java.net.URI;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.example.apitests.framework.config.ApiEnvironment;
import org.example.apitests.framework.filter.CorrelationIdFilter;

/**
 * Reusable request specifications. Every spec attaches request/response to the Allure report.
 */
public final class RequestSpecs {

    private RequestSpecs() {
    }

    /**
     * Starting point for custom specifications: base URI, config, correlation id and Allure filter.
     */
    public static RequestSpecBuilder builder() {
        URI baseUri = ApiEnvironment.current().baseUri();
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(baseUri.getScheme() + "://" + baseUri.getHost())
                .setBasePath(baseUri.getPath() == null ? "" : baseUri.getPath());
        // An explicit port survives spec merging (addRequestSpecification); a port inside the URI string does not
        if (baseUri.getPort() != -1) {
            builder.setPort(baseUri.getPort());
        }
        return builder
                .setConfig(RestAssuredConfigs.defaultConfig())
                .addFilter(new CorrelationIdFilter())
                .addFilter(new AllureRestAssured());
    }

    /** No content negotiation - for plain text, HTML, binary or endpoints where the test sets headers. */
    public static RequestSpecification plain() {
        return builder().build();
    }

    public static RequestSpecification json() {
        return builder()
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }

    public static RequestSpecification xml() {
        return builder()
                .setContentType(ContentType.XML)
                .setAccept(ContentType.XML)
                .build();
    }
}
