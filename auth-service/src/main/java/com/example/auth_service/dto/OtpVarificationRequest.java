package com.example.auth_service.dto;

import lombok.Data;

@Data
public class OtpVarificationRequest {

    private String email;
    private String otp;
}
