package com.example.auth_service.repository;

import com.example.auth_service.model.BlackListedToken;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JwtBlacklistRepository extends MongoRepository<BlackListedToken , String> {
    boolean existsByToken(String token);
}
