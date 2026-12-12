package org.example.demoapi.echo;

import java.util.List;
import java.util.Map;

public record EchoResponse(
        String method,
        String path,
        String query,
        Map<String, List<String>> parameters,
        Map<String, String> headers,
        Map<String, String> cookies,
        String body) {
}
