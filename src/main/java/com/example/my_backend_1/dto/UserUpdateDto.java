package com.example.my_backend_1.dto;

import lombok.Data;

@Data
public class UserUpdateDto {
    private String name;
    private String email;
    private String bio;
    private String role;
    private String status;
}