package com.example.my_backend_1.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class BookCreateRequest {
    private String title;
    private String author;
    private BigDecimal price;
    private String cover_url; // 可选
    private String description; // 可选
    private BigDecimal rating; // 可选
    private Integer category_id;
    private Integer stock; // 可选
    private String isbn; // 可选
}
