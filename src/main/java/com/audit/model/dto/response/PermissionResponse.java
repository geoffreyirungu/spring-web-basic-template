package com.audit.model.dto.response;


import lombok.Data;

@Data
public class PermissionResponse {
    
    private String id;
    private String resource;
    private String action;

}
