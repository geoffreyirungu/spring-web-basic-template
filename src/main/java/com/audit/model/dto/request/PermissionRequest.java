package com.audit.model.dto.request;

import lombok.Data;

@Data
public class PermissionRequest {  

    private String resource;

    private String action;


}
