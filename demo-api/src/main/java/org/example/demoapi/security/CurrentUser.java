package org.example.demoapi.security;

import java.util.List;

public record CurrentUser(String username, List<String> roles) {
}
