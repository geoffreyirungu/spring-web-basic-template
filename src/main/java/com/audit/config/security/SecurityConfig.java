package com.audit.config.security;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.util.Base64;


import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.audit.service.AuthService;
import com.google.crypto.tink.CleartextKeysetHandle;
import com.google.crypto.tink.JsonKeysetWriter;
import com.google.crypto.tink.KeyTemplate;
import com.google.crypto.tink.KeysetHandle;
import com.google.crypto.tink.aead.AeadConfig;
import com.google.crypto.tink.aead.AesGcmKeyManager;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import static org.springframework.security.config.Customizer.withDefaults;

@Slf4j
@RequiredArgsConstructor
@Configuration
public class SecurityConfig {
    
        private final DaoProvider daoProvider;
        private final JwtAuthenticationManagerResolver jwtAuthenticationManagerResolver;
        private final AuthService authService;


        @Bean
        SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

                http
                        .cors(withDefaults())
                        .csrf(AbstractHttpConfigurer::disable)
                        .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                        .exceptionHandling(handling -> handling
                                .authenticationEntryPoint(authenticationEntryPoint())
                                .accessDeniedHandler(accessDeniedHandler()))
                        .oauth2ResourceServer(
                                oauth2ResourceServer -> oauth2ResourceServer
                                        .authenticationManagerResolver(
                                                jwtAuthenticationManagerResolver
                                        ).authenticationEntryPoint(authenticationEntryPoint())
                                        .accessDeniedHandler(accessDeniedHandler()))
                        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                        .authorizeHttpRequests(authorize -> authorize
                                // Error response
                                .requestMatchers("/error").permitAll()
                                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                                // Authentication
                                .requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()
                                // Actuator
                                .requestMatchers(HttpMethod.GET, "/actuator/health/status").permitAll()
                                // Swagger
                                .requestMatchers(HttpMethod.GET, "/swagger-ui/**").permitAll()
                                .requestMatchers(HttpMethod.GET, "/v3/api-docs/**").permitAll()
                                // h2-console
                                .requestMatchers("/h2-console/**").permitAll()
                                // Others
                                .anyRequest().authenticated());
                http.addFilterAt(new JsonUsernamePasswordAuthFilter(authManager(),authService), UsernamePasswordAuthenticationFilter.class);
                return http.build();
        }

        @Bean
        AuthenticationManager authManager(){
                return new ProviderManager(daoProvider);
        }

        @Bean
        KeysetHandle keysetHandle() throws IOException, GeneralSecurityException{
                AeadConfig.register();

                KeyTemplate keyTemplate = AesGcmKeyManager.aes256GcmTemplate();
                KeysetHandle keysetHandle = KeysetHandle.generateNew(keyTemplate);

                // Define the path to the keyset file
                Path keysetPath = Paths.get("aes256_gcm_keyset.txt");

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                CleartextKeysetHandle.write(keysetHandle, JsonKeysetWriter.withOutputStream(baos));
                String keysetJson = baos.toString(StandardCharsets.UTF_8.name());

                String base64Keyset = Base64.getUrlEncoder()/* .withoutPadding()*/
                          .encodeToString(keysetJson.getBytes(StandardCharsets.UTF_8));

        
                Files.writeString(keysetPath, base64Keyset, StandardCharsets.UTF_8);


                log.info("Cleartext keyset saved to file.");
                return keysetHandle;
        }


        @Bean
        AccessDeniedHandler accessDeniedHandler() {
                return new CustomAccessDeniedHandler();
        }

        @Bean
        AuthenticationEntryPoint authenticationEntryPoint(){
                return new CustomAuthenticationEntryPoint();
        }




}
