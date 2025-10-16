package com.example.my_backend_1.dto;

import lombok.Data;

import java.util.List;

@Data
public class OrderRequest {
    private List<OrderItemRequest> items;
    private String shippingAddress;
    private String contactName;
    private String contactPhone;
    private String user; // 提交订单的用户名（或用户标识）
    
    @Data
    public static class OrderItemRequest {
        private Integer bookId;
        private Integer quantity;
    }
} 