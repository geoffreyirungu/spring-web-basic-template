package com.audit.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@ConfigurationProperties(prefix = "token")
@Component
@Data
public class TokenConfig {
    private String nativeIssuer;
    private String foreignIssuerUri;
    private String secret;
}
