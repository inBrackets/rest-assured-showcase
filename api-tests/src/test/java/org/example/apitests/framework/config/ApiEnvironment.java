package org.example.apitests.framework.config;

import java.net.URI;
import java.util.Objects;

/**
 * Where the API under test lives. Published once by {@code DemoApiExtension} before any test runs.
 */
public record ApiEnvironment(URI baseUri, Mode mode) {

    private static volatile ApiEnvironment current;

    public ApiEnvironment {
        Objects.requireNonNull(baseUri, "baseUri");
        Objects.requireNonNull(mode, "mode");
    }

    public static ApiEnvironment current() {
        ApiEnvironment environment = current;
        if (environment == null) {
            throw new IllegalStateException(
                    "API environment is not initialised - annotate the test class with @ApiTest");
        }
        return environment;
    }

    public static void publish(ApiEnvironment environment) {
        current = environment;
    }

    public enum Mode {
        /** Demo API started inside the test JVM on a random port. */
        EMBEDDED,
        /** Tests target an already running instance given by {@code api.baseUri}. */
        EXTERNAL
    }
}
