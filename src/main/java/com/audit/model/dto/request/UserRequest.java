package com.audit.model.dto.request;

import java.util.HashSet;
import java.util.Set;

import lombok.Data;

@Data
public class UserRequest {
    
    private String firstName;

    private String lastName;

    private String email;

    private String password;

    private Set<String> permissions = new HashSet<>();

}
