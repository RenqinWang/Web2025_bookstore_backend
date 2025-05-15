package com.example.my_backend_1.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemDto {
    private Integer id;
    private BookDto book;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal subtotal;
} 