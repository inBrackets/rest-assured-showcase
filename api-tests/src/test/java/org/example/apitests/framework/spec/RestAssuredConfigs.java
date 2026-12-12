package org.example.apitests.framework.spec;

import java.nio.charset.StandardCharsets;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.json.JsonMapper;
import io.restassured.config.EncoderConfig;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.JsonConfig;
import io.restassured.config.LogConfig;
import io.restassured.config.ObjectMapperConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SessionConfig;
import io.restassured.filter.log.LogDetail;
import io.restassured.mapper.ObjectMapperType;
import io.restassured.path.json.config.JsonPathConfig;

/**
 * Central {@link RestAssuredConfig}. Built per specification instead of mutating the static
 * {@code RestAssured.config}, which keeps tests safe to run in parallel.
 */
public final class RestAssuredConfigs {

    public static final String SESSION_COOKIE = "DEMO_SESSION";

    private static final int CONNECT_TIMEOUT_MS = 5_000;
    private static final int SOCKET_TIMEOUT_MS = 15_000;

    private static final ObjectMapper OBJECT_MAPPER = JsonMapper.builder()
            .findAndAddModules()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .serializationInclusion(JsonInclude.Include.NON_NULL)
            .build();

    private RestAssuredConfigs() {
    }

    // RestAssuredConfig is immutable - every .xxxConfig(..) returns a copy - so one shared instance is safe
    private static final RestAssuredConfig DEFAULT_CONFIG = RestAssuredConfig.config()
                .objectMapperConfig(ObjectMapperConfig.objectMapperConfig()
                        .defaultObjectMapperType(ObjectMapperType.JACKSON_2)
                        .jackson2ObjectMapperFactory((type, charset) -> OBJECT_MAPPER))
                // Decimal JSON numbers become Double (default is Float) - easier Hamcrest comparisons
                .jsonConfig(JsonConfig.jsonConfig().numberReturnType(JsonPathConfig.NumberReturnType.DOUBLE))
                .encoderConfig(EncoderConfig.encoderConfig().defaultContentCharset(StandardCharsets.UTF_8))
                .logConfig(LogConfig.logConfig()
                        .enableLoggingOfRequestAndResponseIfValidationFails(LogDetail.ALL)
                        .enablePrettyPrinting(true)
                        .blacklistHeader("Authorization", "Cookie", "Set-Cookie"))
                .sessionConfig(SessionConfig.sessionConfig().sessionIdName(SESSION_COOKIE))
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", CONNECT_TIMEOUT_MS)
                        .setParam("http.socket.timeout", SOCKET_TIMEOUT_MS));

    public static RestAssuredConfig defaultConfig() {
        return DEFAULT_CONFIG;
    }

    public static ObjectMapper objectMapper() {
        return OBJECT_MAPPER;
    }
}
