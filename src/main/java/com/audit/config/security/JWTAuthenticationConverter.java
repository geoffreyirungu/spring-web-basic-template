package com.audit.config.security;

import java.util.Collection;

import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpStatus;
import org.springframework.lang.Nullable;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.audit.config.TokenConfig;
import com.audit.config.enums.TokenType;
import com.audit.model.entity.user_management.User;
import com.audit.model.repo.UserRepository;
import com.audit.utils.JWTUtils;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JWTAuthenticationConverter implements Converter<Jwt,AbstractAuthenticationToken>{

    private final UserRepository userRepository;
    private final TokenConfig tokenConfig;
    private final JWTUtils jwtUtils;

    @Override
    @Nullable
    public AbstractAuthenticationToken convert(Jwt jwt) {
        String username = jwt.getClaimAsString("email");

        User user = userRepository.findByEmailIgnoreCase(username)
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found."));

        Collection<? extends GrantedAuthority> authorities = null;
        
        if(!jwt.getClaimAsString("iss").equals(tokenConfig.getNativeIssuer()) || jwt.getClaimAsString("type").equals(TokenType.ACCESS.toString()))
            authorities = user.getAuthorities();

        jwtUtils.saveForeignToken(jwt, user);

        return new JwtAuthenticationToken(jwt, authorities, username);
    }
    
}
