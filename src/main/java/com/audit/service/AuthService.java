package com.audit.service;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.audit.model.dto.response.UserResponse;
import com.audit.model.entity.user_management.User;
import com.audit.model.mapper.UserMapper;
import com.audit.utils.JWTUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final JWTUtils jwtUtils;
    private final UserMapper userMapper;

    public UserResponse getCurrentUser(){
        return userMapper.toResponse(jwtUtils.getCurrentUser());
    }

    public Map<String,String> generateToken(User user){
        return Map.of("accessToken",jwtUtils.generateAccessToken(user),
                      "refreshToken",jwtUtils.generateRefreshToken(user)
                    );
    }

    public Map<String,String> refreshToken(Jwt jwt){
        return Map.of("accessToken",jwtUtils.refreshAccessToken(jwt),
                      "refreshToken",jwtUtils.generateRefreshToken(jwt)
                    );
    }

    public void logout(){
        User user = jwtUtils.getCurrentUser();

        if(user == null)
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "User not logged in");
        
        jwtUtils.revokeAllExistingTokens(user);

    }    
}
