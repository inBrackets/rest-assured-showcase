package org.example.demoapi.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

/**
 * Issues opaque bearer tokens. Deliberately simple - a real system would use JWTs or an authorization server.
 */
@Service
public class TokenService {

    private final Map<String, IssuedToken> tokens = new ConcurrentHashMap<>();
    private final Clock clock;
    private final Duration ttl;

    public TokenService(Clock clock, DemoSecurityProperties properties) {
        this.clock = clock;
        this.ttl = properties.tokenTtl();
    }

    public IssuedToken issue(Authentication authentication) {
        var token = new IssuedToken(
                UUID.randomUUID().toString(),
                authentication.getName(),
                List.copyOf(authentication.getAuthorities()),
                clock.instant().plus(ttl));
        tokens.put(token.value(), token);
        return token;
    }

    public Optional<Authentication> authenticate(String tokenValue) {
        IssuedToken token = tokens.get(tokenValue);
        if (token == null) {
            return Optional.empty();
        }
        if (token.expiresAt().isBefore(clock.instant())) {
            tokens.remove(tokenValue);
            return Optional.empty();
        }
        return Optional.of(UsernamePasswordAuthenticationToken.authenticated(token.username(), null, token.authorities()));
    }

    public Duration ttl() {
        return ttl;
    }

    public record IssuedToken(String value, String username, Collection<? extends GrantedAuthority> authorities,
                              Instant expiresAt) {
    }
}
