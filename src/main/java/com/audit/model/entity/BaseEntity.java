package com.audit.model.entity;


import org.hibernate.annotations.SoftDelete;
import org.hibernate.envers.Audited;

import com.audit.utils.uuid.GeneratedULID;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

@Audited
@SoftDelete
@MappedSuperclass
@Getter
@Setter
public class BaseEntity extends Auditable<AuditUser>{
    
    @Id
    @Column(name = "id", updatable = false, nullable = false)
    @GeneratedULID
    private String id;

}
