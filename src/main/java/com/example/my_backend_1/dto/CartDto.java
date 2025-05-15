package com.example.my_backend_1.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CartDto {
    private List<CartItemDto> items;
    private Integer totalQuantity;
    private BigDecimal totalAmount;
} 