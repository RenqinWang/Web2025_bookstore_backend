package com.example.my_backend_1.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BookDto {
    private Integer id;
    private String title;
    private String author;
    private BigDecimal price;
    private String coverUrl;
    private String description;
    private BigDecimal rating;
    private CategoryDto category;
    private boolean favorite;
    private Integer stock;
    private String isbn;
    private String status;
} 