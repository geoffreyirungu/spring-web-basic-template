package com.audit.model.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.audit.model.entity.user_management.Token;
import com.audit.model.entity.user_management.User;

public interface TokenRepository extends JpaRepository<Token,String>{
    void deleteAllByUserAndType(User user, String type);

    @Query(value = "SELECT CASE WHEN COUNT(*) > 0 THEN true ELSE false END FROM tokens t WHERE t.id = :id AND t.deleted = :deleted", nativeQuery = true)
    boolean tokenExists(@Param("id") String id, @Param("deleted") boolean deleted);

}
