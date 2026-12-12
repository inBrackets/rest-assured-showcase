package org.example.demoapi.echo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Mirrors the received request back as JSON. Ideal for verifying what REST Assured actually sends.
 */
@RestController
public class EchoController {

    @RequestMapping(path = "/api/echo/**", produces = MediaType.APPLICATION_JSON_VALUE)
    public EchoResponse echo(HttpServletRequest request) throws IOException {
        // Parameters must be read first - for form posts this consumes the body
        Map<String, List<String>> parameters = new TreeMap<>();
        request.getParameterMap().forEach((name, values) -> parameters.put(name, List.of(values)));

        String body = StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8);

        return new EchoResponse(
                request.getMethod(),
                request.getRequestURI(),
                request.getQueryString(),
                parameters,
                headers(request),
                cookies(request),
                body.isEmpty() ? null : body);
    }

    private static Map<String, String> headers(HttpServletRequest request) {
        Map<String, String> headers = new TreeMap<>();
        for (String name : Collections.list(request.getHeaderNames())) {
            headers.put(name.toLowerCase(Locale.ROOT), String.join(", ", Collections.list(request.getHeaders(name))));
        }
        return headers;
    }

    private static Map<String, String> cookies(HttpServletRequest request) {
        Map<String, String> cookies = new TreeMap<>();
        if (request.getCookies() != null) {
            Arrays.stream(request.getCookies()).forEach(cookie -> cookies.put(cookie.getName(), valueOf(cookie)));
        }
        return cookies;
    }

    private static String valueOf(Cookie cookie) {
        return cookie.getValue();
    }
}
