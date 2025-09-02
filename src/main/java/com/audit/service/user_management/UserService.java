package com.audit.service.user_management;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.audit.model.dto.request.UserRequest;
import com.audit.model.dto.response.UserResponse;
import com.audit.model.entity.user_management.Permission;
import com.audit.model.entity.user_management.User;
import com.audit.model.mapper.UserMapper;
import com.audit.model.repo.PermissionRepository;
import com.audit.model.repo.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService{

    private final UserRepository userRepository;
    private final PermissionRepository permissionRepository;
    private final PasswordEncoder encoder;
    private final UserMapper userMapper;

    public UserResponse createUser(UserRequest userRequest){
        User user = new User();

        user.setEmail(userRequest.getEmail());
        user.setPassword(encoder.encode(userRequest.getPassword()));
        user.setPermissions(getPermissionByIds(userRequest.getPermissions()));

        return userMapper.toResponse(userRepository.save(user));
    }

    public UserResponse updateUser(String id, UserRequest userRequest){
        User user = userRepository.findById(id).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "User not found."
                    )
        );

        user.setEmail(userRequest.getEmail());
        user.setPassword(encoder.encode(userRequest.getPassword()));
        user.setPermissions(getPermissionByIds(userRequest.getPermissions()));

        return userMapper.toResponse(userRepository.save(user));
    }

    public UserResponse getUser(String email){
        User user = userRepository.findByEmailIgnoreCase(email).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Invalid username: " + email
                    )
        );

        return userMapper.toResponse(userRepository.save(user));
    }

    public void deleteUser(String id){
        User user = userRepository.findById(id).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Invalid user id: " + id
                    )
        );
        
        userRepository.delete(user);
        
    }

    public Set<Permission> getPermissionByIds(Set<String> permissionIds) {
        List<Permission> permissions = permissionRepository.findAllById(permissionIds);
        Set<String> foundPermissionIds = permissions.stream().map(Permission::getId).collect(Collectors.toSet());

        List<String> invalidRoleIds = permissionIds.stream()
                .filter(id -> !foundPermissionIds.contains(id))
                .toList();

        if (!invalidRoleIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Invalid role IDs: " + invalidRoleIds
            );
        }

        return new HashSet<>(permissions);
    }

}
