package com.audit.controller;

import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.audit.model.dto.request.LoginRequest;
import com.audit.model.dto.response.UserResponse;
import com.audit.service.AuthService;
import com.audit.utils.api.APIResponse;


import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static com.audit.config.constants.AppMessages.LOGOUT_MESSAGE;

@Slf4j
@RestController
@RequestMapping(path = "/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;

    @GetMapping("/me")
    public APIResponse<UserResponse> getCurrentUser(HttpServletRequest httpRequest) {
        UserResponse response = authService.getCurrentUser();
        return APIResponse.ok(response, httpRequest.getRequestURI());
    }

    @PostMapping("/login")
    public APIResponse<Map<String, String>> login(@RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        return APIResponse.ok(Map.of("Message","This endpoint is handled by a filter, not a controller."), httpRequest.getRequestURI());
    }

    @PostMapping("/refresh")
    public APIResponse<Map<String, String>> refresh(Authentication authentication,HttpServletRequest httpRequest) {
        Jwt jwt = ((JwtAuthenticationToken) authentication).getToken();
        Map<String, String> response = authService.refreshToken(jwt);
        return APIResponse.ok(response, httpRequest.getRequestURI());
    }

    @PostMapping("/logout")
    public APIResponse<String> logout(HttpServletRequest httpRequest) {
        authService.logout();
        return APIResponse.ok(LOGOUT_MESSAGE, httpRequest.getRequestURI());
    }

}
