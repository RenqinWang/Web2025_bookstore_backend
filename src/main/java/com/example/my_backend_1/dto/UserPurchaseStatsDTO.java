package com.example.my_backend_1.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class UserPurchaseStatsDTO {
    private Integer totalBooks;
    private BigDecimal totalAmount;
    private List<UserPurchaseBookDTO> books;
} 