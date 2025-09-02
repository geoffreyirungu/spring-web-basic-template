package com.audit.controller.user_management;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.audit.model.dto.request.PermissionRequest;
import com.audit.model.dto.response.PermissionResponse;
import com.audit.service.user_management.PermissionService;
import com.audit.utils.api.APIResponse;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(path = "/api/v1/permissions")
@RequiredArgsConstructor
public class PermissionController {
    
    private final PermissionService permissionService;

    @GetMapping("/{id}")
    public APIResponse<PermissionResponse> getPermission(@PathVariable String id, HttpServletRequest httpRequest){
        return APIResponse.ok(permissionService.getPermission(id), httpRequest.getRequestURI());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public APIResponse<PermissionResponse> createPermission(@RequestBody PermissionRequest request, HttpServletRequest httpRequest){
        return APIResponse.created(permissionService.createPermission(request), httpRequest.getRequestURI());
    }

    @PutMapping("/{id}")
    public APIResponse<PermissionResponse> updatePermission(@PathVariable String id, @RequestBody PermissionRequest request, HttpServletRequest httpRequest){
        return APIResponse.ok(permissionService.updatePermission(id, request), httpRequest.getRequestURI());
    }


}
