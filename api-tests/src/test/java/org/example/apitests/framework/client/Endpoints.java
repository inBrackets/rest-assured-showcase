package org.example.apitests.framework.client;

/**
 * Paths of the stateless utility endpoints. Resource endpoints live on their clients
 * ({@link BooksClient#BOOKS}, {@link AuthClient#TOKEN}).
 */
public final class Endpoints {

    public static final String PING = "/api/ping";
    public static final String ECHO = "/api/echo";
    public static final String STATUS = "/api/status/{code}";
    public static final String DELAY = "/api/delay";
    public static final String REDIRECT = "/api/redirect";
    public static final String RESPONSE_HEADERS = "/api/response-headers";
    public static final String HTML = "/api/html";

    private Endpoints() {
    }
}
