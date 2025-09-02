package com.audit.utils;

import java.util.Optional;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import com.audit.model.entity.AuditUser;
import com.audit.model.entity.user_management.User;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AuditorAwareImpl implements AuditorAware<AuditUser> {

    @SuppressWarnings("null")
    @Override
    public Optional<AuditUser> getCurrentAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if(authentication == null || !authentication.isAuthenticated())
            return Optional.empty();
        
        Object principal = authentication.getPrincipal();

        if(principal instanceof User user)
            return Optional.of(new AuditUser(user.getId(),user.getEmail()));
        
        if(principal instanceof Jwt jwt)
            return Optional.of(new AuditUser(jwt.getSubject(),jwt.getClaimAsString("email")));

        log.warn("Unable to extract AuditUser from principal: {}", principal.getClass());
        return Optional.empty();
    }
    
}
