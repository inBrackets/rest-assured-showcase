package org.example.demoapi.security;

import java.time.Duration;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "demo.security")
public record DemoSecurityProperties(
        @DefaultValue("PT1H") Duration tokenTtl,
        @DefaultValue List<DemoUser> users) {

    public record DemoUser(String username, String password, List<String> roles) {
    }
}
