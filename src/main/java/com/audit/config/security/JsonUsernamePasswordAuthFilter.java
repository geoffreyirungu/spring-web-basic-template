package com.audit.config.security;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;


import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.audit.model.dto.request.LoginRequest;
import com.audit.model.entity.user_management.User;
import com.audit.service.AuthService;
import com.audit.utils.MDCUtils;
import com.audit.utils.api.APIResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;


@Slf4j
public class JsonUsernamePasswordAuthFilter extends UsernamePasswordAuthenticationFilter{

    private final ObjectMapper objectMapper = new ObjectMapper();

    @SuppressWarnings("null")
    public JsonUsernamePasswordAuthFilter(AuthenticationManager authenticationManager, AuthService authService) {
        super.setAuthenticationManager(authenticationManager);
        setFilterProcessesUrl("/api/v1/auth/login"); // custom login path
        setAuthenticationSuccessHandler((req, res, auth) -> {
            // ✅ Success handler - just proceed
            res.setStatus(HttpServletResponse.SC_OK);
            res.setContentType("application/json");

            User user = (User) auth.getPrincipal();

            MDCUtils.setMDCAuthenticationResponse(res, auth, null);

            APIResponse<Map<String, String>> responseBody = APIResponse.ok(authService.generateToken(user), req.getRequestURI());
            res.getWriter().write(new ObjectMapper().writeValueAsString(responseBody));
        });

        setAuthenticationFailureHandler((req, res, ex) -> {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/json");

            MDCUtils.setMDCAuthenticationResponse(res, null, ex);

            APIResponse<Map<String, String>> apiResponse = APIResponse.unauthorized(Map.of("error",ex.getMessage()), req.getRequestURI());
            res.getWriter().write(new ObjectMapper().writeValueAsString(apiResponse));
        });
    }


    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException {

        try (InputStream is = request.getInputStream()) {
            LoginRequest credentials = objectMapper.readValue(is, LoginRequest.class);
            String username = credentials.getUsername();
            String password = credentials.getPassword();

            log.info("user {} trying to log in.",username);
            UsernamePasswordAuthenticationToken authRequest =
                    new UsernamePasswordAuthenticationToken(username, password);
            return this.getAuthenticationManager().authenticate(authRequest);
        } catch (IOException e) {
            log.error(e.getMessage(), e.fillInStackTrace());
            throw new AuthenticationServiceException("Invalid login request format");
        }
    }
}
