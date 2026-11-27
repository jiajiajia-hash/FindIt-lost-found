package com.findit.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "findit.jwt")
public class JwtProperties {
    private String secret;
    private long expirationHours = 168;
}
