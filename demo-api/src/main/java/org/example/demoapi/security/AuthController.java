package org.example.demoapi.security;

import java.util.Map;

import org.example.demoapi.book.BookService;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
public class AuthController {

    private static final String PASSWORD_GRANT = "password";

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final BookService bookService;

    public AuthController(AuthenticationManager authenticationManager, TokenService tokenService,
                          BookService bookService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
        this.bookService = bookService;
    }

    /**
     * OAuth2-style "resource owner password" token endpoint (form encoded, snake_case response).
     */
    @PostMapping(path = "/auth/token", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public TokenResponse token(@RequestParam("grant_type") String grantType,
                               @RequestParam String username,
                               @RequestParam String password) {
        if (!PASSWORD_GRANT.equals(grantType)) {
            throw new IllegalArgumentException("Unsupported grant_type: " + grantType);
        }
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(username, password));
        TokenService.IssuedToken token = tokenService.issue(authentication);
        return new TokenResponse(token.value(), "Bearer", tokenService.ttl().toSeconds());
    }

    @GetMapping("/me")
    public CurrentUser me(Authentication authentication) {
        return new CurrentUser(authentication.getName(), authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .sorted()
                .toList());
    }

    @GetMapping("/admin/stats")
    public Map<String, Object> adminStats() {
        return Map.of("totalBooks", bookService.count());
    }
}
