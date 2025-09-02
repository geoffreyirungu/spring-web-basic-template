package com.audit.model.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.audit.model.entity.user_management.Permission;

public interface PermissionRepository extends JpaRepository<Permission,String>{
    Optional<Permission> findByResourceAndAction(String resource, String action);
}
