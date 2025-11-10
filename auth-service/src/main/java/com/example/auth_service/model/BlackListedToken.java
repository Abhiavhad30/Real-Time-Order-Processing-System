package com.example.auth_service.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "jwt_blacklist")
public class BlackListedToken {

    @Id
    private String id;

    private String token;
    private Date blacklistedAt;

    public BlackListedToken(String token, Date date) {
    }
}
