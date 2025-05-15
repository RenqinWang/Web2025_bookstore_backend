package com.example.my_backend_1.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FavoriteDto {
    private Integer id;
    private BookDto book;
    private LocalDateTime createdAt;
} 