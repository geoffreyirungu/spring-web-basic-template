package com.audit.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@ConfigurationProperties(prefix = "encryption")
@Component
@Data
public class EncryptionConfig {
    private String tinkAesGcmKey;
}
