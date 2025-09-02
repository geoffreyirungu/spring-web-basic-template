package com.audit.service.user_management;


import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.audit.model.dto.request.PermissionRequest;
import com.audit.model.dto.response.PermissionResponse;
import com.audit.model.entity.user_management.Permission;
import com.audit.model.repo.PermissionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PermissionService {
    
    private final PermissionRepository permissionRepository;
    private final ModelMapper modelMapper;

    public PermissionResponse createPermission(PermissionRequest request){
        Permission permission = modelMapper.map(request, Permission.class);
        
        return modelMapper.map(permissionRepository.save(permission), PermissionResponse.class);
    }

    public PermissionResponse updatePermission(String permissionId, PermissionRequest request){
        Permission permission = permissionRepository.findById(permissionId).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Invalid permission id: " + permissionId
                    )
        );

        //permission.setAction(request.getAction());
        //permission.setResource(request.getResource());
        modelMapper.map(request,permission);

        return modelMapper.map(permissionRepository.save(permission), PermissionResponse.class);
    }

    public PermissionResponse getPermission(String permissionId){
        Permission permission = permissionRepository.findById(permissionId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Invalid permission id: " + permissionId
                        )
            );

        return modelMapper.map(permission, PermissionResponse.class);
    }

}
