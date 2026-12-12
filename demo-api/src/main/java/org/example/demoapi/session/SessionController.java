package org.example.demoapi.session;

import java.time.Duration;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Cookie based session flow used to demonstrate cookie matchers and REST Assured's {@code SessionFilter}.
 */
@RestController
@RequestMapping(path = "/api/session", produces = MediaType.APPLICATION_JSON_VALUE)
public class SessionController {

    public static final String COOKIE_NAME = "DEMO_SESSION";
    private static final String COOKIE_PATH = "/api/session";
    private static final Duration COOKIE_MAX_AGE = Duration.ofMinutes(30);

    private final SessionStore store;

    SessionController(SessionStore store) {
        this.store = store;
    }

    @PostMapping(path = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SessionView> login(@Valid @RequestBody LoginRequest request) {
        Session session = store.create(request.username());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie(session.id(), COOKIE_MAX_AGE).toString())
                .body(SessionView.of(session));
    }

    @GetMapping("/profile")
    public SessionView profile(@CookieValue(name = COOKIE_NAME, required = false) String sessionId) {
        return SessionView.of(store.visit(sessionId));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@CookieValue(name = COOKIE_NAME, required = false) String sessionId) {
        store.invalidate(sessionId);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO).toString())
                .build();
    }

    private static ResponseCookie cookie(String value, Duration maxAge) {
        return ResponseCookie.from(COOKIE_NAME, value)
                .httpOnly(true)
                .path(COOKIE_PATH)
                .maxAge(maxAge)
                .sameSite("Lax")
                .build();
    }

    public record LoginRequest(@NotBlank String username) {
    }

    public record SessionView(String username, int visits) {

        static SessionView of(Session session) {
            return new SessionView(session.username(), session.visits());
        }
    }
}
