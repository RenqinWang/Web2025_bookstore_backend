package com.example.my_backend_1.dto;

import lombok.Data;

@Data
public class UserRegistrationDto {
    private String username;
    private String password;
    private String name;
    private String email;
    // 可以添加 bio, avatar 等可选字段
}