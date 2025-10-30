package com.example.my_backend_1.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BookSummaryDto {
    private Integer id;
    private String title;
    private String author;
    private BigDecimal price;
    private String coverUrl;
    private BigDecimal rating;
    private CategoryDto category;
    private String status;
}
