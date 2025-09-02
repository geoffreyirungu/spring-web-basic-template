package com.audit.config.security;


import java.util.HashMap;
import java.util.Map;
import java.util.Set;


import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationManagerResolver;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.stereotype.Component;

import com.audit.config.TokenConfig;
import com.audit.utils.JWTUtils;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.JWTParser;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationManagerResolver implements AuthenticationManagerResolver<HttpServletRequest>{

    private final Map<String, AuthenticationManager> authenticationManagers = new HashMap<>();
    private final JWTUtils jwtUtils;
    private final JwtDecoder decoder;
    private final TokenConfig tokenConfig;
    private final JWTAuthenticationConverter jwtAuthenticationConverter;

    private final BearerTokenResolver bearerTokenResolver = new DefaultBearerTokenResolver();

    @SneakyThrows
    @Override
    public AuthenticationManager resolve(HttpServletRequest context) {
        String token = bearerTokenResolver.resolve(context);
        JWTClaimsSet claims = JWTParser.parse(token).getJWTClaimsSet();
        String nativeIssuer = tokenConfig.getNativeIssuer();
        String issuer = claims.getIssuer();
        Set<String> allowedIssuers = Set.of(tokenConfig.getForeignIssuerUri().split(";"));

        if (!allowedIssuers.contains(issuer) && !nativeIssuer.equals(issuer)) {
            throw new IllegalStateException("Invalid issuer: " + issuer);
        }

        
        jwtUtils.validateToken(token);

        return authenticationManagers.computeIfAbsent(issuer, key -> {

            JwtDecoder jwtDecoder = !nativeIssuer.equals(key)
                                        ? NimbusJwtDecoder.withIssuerLocation(key).build()
                                        : decoder;
                
            JwtAuthenticationProvider provider = new JwtAuthenticationProvider(jwtDecoder);
            provider.setJwtAuthenticationConverter(jwtAuthenticationConverter);
            return provider::authenticate;
        });
    }

    
}
