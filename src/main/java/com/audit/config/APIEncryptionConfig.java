package com.audit.config;

import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;
import lombok.SneakyThrows;

@ConfigurationProperties(prefix = "api-encryption")
@Component
@Data
public class APIEncryptionConfig {
    
    private String rsaPrivateKey;
    private String rsaPublicKey;

    @SneakyThrows
    public RSAPrivateKey getPrivateKey(){
        byte[] bytes = Base64.getDecoder().decode(rsaPrivateKey);

        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(bytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return (RSAPrivateKey) keyFactory.generatePrivate(spec);
    }

    @SneakyThrows
    public RSAPublicKey getPublicKey(){
        byte[] bytes = Base64.getDecoder().decode(rsaPublicKey);

        X509EncodedKeySpec spec = new X509EncodedKeySpec(bytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return (RSAPublicKey) keyFactory.generatePublic(spec);
    }

}
