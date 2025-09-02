package com.audit.config.security;

import java.util.Base64;
import java.util.UUID;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.OctetSequenceKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;

import static com.audit.config.constants.TokenConstants.JWS_MAC_ALGORITHM;
import static com.audit.config.constants.TokenConstants.MAC_ALGORITHM_STRING;

@Configuration
public class JwtConfig {
    
    @Value("${token.secret}")
    private String secret;

    @Bean
    JwtEncoder jwtEncoder() {
        OctetSequenceKey jwk = new OctetSequenceKey.Builder(Base64.getDecoder().decode(secret))
                .keyID(UUID.randomUUID().toString())
                .build();

        JWKSource<SecurityContext> jwkSource = new ImmutableJWKSet<>(new JWKSet(jwk));
        return new NimbusJwtEncoder(jwkSource);
    }

    @Bean
    JwtDecoder jwtDecoder() {
            byte[] jwtSecret = Base64.getDecoder().decode(secret);
            // Wrap the byte[] into a SecretKey object
            SecretKey secretKey = new SecretKeySpec(jwtSecret, 0, jwtSecret.length, MAC_ALGORITHM_STRING);

            // Create the decoder for HS256
            return NimbusJwtDecoder.withSecretKey(secretKey).macAlgorithm(JWS_MAC_ALGORITHM).build();
    }


}
