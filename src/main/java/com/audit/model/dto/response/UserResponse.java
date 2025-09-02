package com.audit.model.dto.response;

import java.util.Set;

import lombok.Data;

@Data
public class UserResponse {
    
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private Set<PermissionResponse> permissionResponses;

}
