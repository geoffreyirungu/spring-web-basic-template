package com.audit.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import com.audit.model.entity.AuditUser;
import com.audit.utils.AuditorAwareImpl;

@EnableJpaAuditing
@Configuration
public class JPAConfig {
    
    @Bean
    AuditorAware<AuditUser> auditorAware(){
        return new AuditorAwareImpl();
    }

}
