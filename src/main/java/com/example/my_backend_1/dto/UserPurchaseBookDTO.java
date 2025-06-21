package com.example.my_backend_1.dto;

import lombok.Data;

@Data
public class UserPurchaseBookDTO {
    private Integer bookId;
    private String title;
    private String isbn;
    private Integer quantity;
} 