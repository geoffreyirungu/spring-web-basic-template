package com.audit.model.mapper;

import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.audit.model.dto.response.PermissionResponse;
import com.audit.model.dto.response.UserResponse;
import com.audit.model.entity.user_management.User;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserMapper {
    
    private final ModelMapper modelMapper;

    public UserResponse toResponse(User user) {
        if(user == null)
            return null;

        UserResponse response = modelMapper.map(user, UserResponse.class);
        response.setPermissionResponses(
            user.getPermissions().stream()
                .map(p -> modelMapper.map(p, PermissionResponse.class))
                .collect(Collectors.toSet())
        );
        return response;
    }

}
