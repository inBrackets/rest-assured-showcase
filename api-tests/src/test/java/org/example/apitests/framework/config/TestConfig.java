package org.example.apitests.framework.config;

import java.net.URI;
import java.util.Optional;

/**
 * Resolves test configuration from JVM system properties first, then environment variables.
 * <p>
 * Gradle forwards {@code -Papi.*} properties as system properties, e.g.
 * {@code ./gradlew test -Papi.baseUri=http://localhost:8080}.
 */
public final class TestConfig {

    private TestConfig() {
    }

    /**
     * @return base URI of an already running API; empty means "start the demo API in-process"
     */
    public static Optional<URI> externalBaseUri() {
        return value("api.baseUri", "API_BASE_URI").map(URI::create);
    }

    public static Credentials adminCredentials() {
        return new Credentials(
                value("api.admin.username", "API_ADMIN_USERNAME").orElse("admin"),
                value("api.admin.password", "API_ADMIN_PASSWORD").orElse("admin-secret"));
    }

    public static Credentials userCredentials() {
        return new Credentials(
                value("api.user.username", "API_USER_USERNAME").orElse("user"),
                value("api.user.password", "API_USER_PASSWORD").orElse("user-secret"));
    }

    private static Optional<String> value(String systemProperty, String environmentVariable) {
        return Optional.ofNullable(System.getProperty(systemProperty))
                .or(() -> Optional.ofNullable(System.getenv(environmentVariable)))
                .filter(v -> !v.isBlank());
    }

    public record Credentials(String username, String password) {

        @Override
        public String toString() {
            return "Credentials[username=" + username + ", password=****]";
        }
    }
}
