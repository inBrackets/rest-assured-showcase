package org.example.demoapi.utility;

import java.net.URI;
import java.util.Map;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Stateless helper endpoints (httpbin-style). Has no dependencies so it can also be used with
 * {@code RestAssuredMockMvc.standaloneSetup(..)}.
 */
@RestController
@RequestMapping("/api")
public class UtilityController {

    private static final long MAX_DELAY_MS = 10_000;

    @GetMapping(path = "/ping", produces = MediaType.TEXT_PLAIN_VALUE)
    public String ping() {
        return "pong";
    }

    @GetMapping("/status/{code}")
    public ResponseEntity<Map<String, Object>> status(@PathVariable int code) {
        HttpStatus status = HttpStatus.resolve(code);
        if (status == null || code < 200) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported status code: " + code);
        }
        if (status == HttpStatus.NO_CONTENT || status == HttpStatus.NOT_MODIFIED) {
            return ResponseEntity.status(status).build();
        }
        return ResponseEntity.status(status).body(Map.of("code", code, "reason", status.getReasonPhrase()));
    }

    @GetMapping("/delay")
    public Map<String, Object> delay(@RequestParam @Min(0) @Max(MAX_DELAY_MS) long ms) throws InterruptedException {
        Thread.sleep(ms);
        return Map.of("delayedMs", ms);
    }

    /**
     * Only relative targets are accepted to avoid acting as an open redirect.
     */
    @GetMapping("/redirect")
    public ResponseEntity<Void> redirect(@RequestParam(defaultValue = "/api/ping") String to) {
        if (!to.startsWith("/") || to.startsWith("//")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only relative redirect targets are allowed");
        }
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(to)).build();
    }

    /**
     * Every query parameter is returned as a response header (multi-value aware).
     */
    @GetMapping(path = "/response-headers", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MultiValueMap<String, String>> responseHeaders(
            @RequestParam MultiValueMap<String, String> headers) {
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.addAll(headers);
        return ResponseEntity.ok().headers(responseHeaders).body(headers);
    }

    @GetMapping(path = "/html", produces = MediaType.TEXT_HTML_VALUE)
    public String html() {
        return """
                <html>
                  <head><title>Demo API</title></head>
                  <body>
                    <h1>Endpoints</h1>
                    <ul>
                      <li>books</li>
                      <li>files</li>
                      <li>session</li>
                    </ul>
                  </body>
                </html>
                """;
    }
}
