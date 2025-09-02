package com.audit.model.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.audit.model.entity.user_management.User;

public interface UserRepository extends JpaRepository<User,String>{
    Optional<User> findByEmail(String username);
    Optional<User> findByEmailIgnoreCase(String username);
}
