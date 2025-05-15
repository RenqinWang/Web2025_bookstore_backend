package com.example.my_backend_1.dto;

import lombok.Data;

import java.util.List;

@Data
public class OrderRequest {
    private List<OrderItemRequest> items;
    private String shippingAddress;
    private String contactName;
    private String contactPhone;
    
    @Data
    public static class OrderItemRequest {
        private Integer bookId;
        private Integer quantity;
    }
} 