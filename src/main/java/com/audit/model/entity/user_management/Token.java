package com.audit.model.entity.user_management;


import java.time.Instant;

import org.hibernate.annotations.SoftDelete;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tokens")
@SoftDelete
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Token{
    
    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private String id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "expires_at")
    private Instant expiresAt;
    
    @Column(name = "issued_at")
    private Instant issuedAt;

    @Column(name = "last_used_at")
    private Instant lastUsedAt;
    
    @Column(name = "type")
    private String type;

    @Column(name = "token", columnDefinition = "TEXT")
    private String value;

    public boolean isExpired() {
        return expiresAt.isBefore(Instant.now());
    }



}
