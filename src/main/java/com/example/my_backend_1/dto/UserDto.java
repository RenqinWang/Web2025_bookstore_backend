package com.example.my_backend_1.dto;

import lombok.Data;

@Data
public class UserDto {
    private Integer id;
    private String username;
    private String name;
    private String avatar;
    private String role;
    private String email;
    private String bio;
    private String status;
}