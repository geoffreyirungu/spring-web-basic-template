package com.audit.model.entity.user_management;

import java.util.HashSet;
import java.util.Set;

import org.hibernate.envers.Audited;
import org.springframework.security.core.GrantedAuthority;

import com.audit.model.entity.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Audited
@Entity
@Getter
@Setter
@Table(name = "permissions")
public class Permission extends BaseEntity implements GrantedAuthority{
    
    @Column(name = "resource", nullable = false)
    private String resource;
    
    @Column(name = "description", nullable = false)
    private String action;

    @JsonIgnore
    @ManyToMany(mappedBy = "permissions")
    private Set<User> users = new HashSet<>();

    @Override
    public String getAuthority() {
        return resource+":"+action;
    }

}
