package com.example.my_backend_1.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
    // private boolean remember; // 对应 "remember-me"
}