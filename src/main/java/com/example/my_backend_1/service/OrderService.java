package com.example.my_backend_1.service;

import com.example.my_backend_1.dto.OrderDto;
import com.example.my_backend_1.dto.OrderItemDto;
import com.example.my_backend_1.dto.OrderRequest;
import org.springframework.data.domain.Page;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderService {
    // 创建订单
    @Transactional(propagation = Propagation.REQUIRED)
    OrderDto createOrder(OrderRequest orderRequest);
    
    // 获取当前用户的所有订单
    Page<OrderDto> getCurrentUserOrders(Integer page, Integer size);
    
    // 根据状态获取当前用户的订单
    Page<OrderDto> getCurrentUserOrdersByStatus(String status, Integer page, Integer size);
    
    // 获取订单详情
    Optional<OrderDto> getOrderById(Integer orderId);
    
    // 获取订单的所有订单项
    List<OrderItemDto> getOrderItems(Integer orderId);
    
    // 取消订单
    OrderDto cancelOrder(Integer orderId);
    
    // 管理员获取所有订单（支持多种过滤条件）
    Page<OrderDto> getAllOrders(String status, String bookTitle, LocalDateTime startDate, LocalDateTime endDate, String query, Integer page, Integer pageSize);

    // 用户端：多条件获取当前用户订单
    Page<OrderDto> getCurrentUserOrdersWithFilter(String status, String query, LocalDateTime startDate, LocalDateTime endDate, Integer page, Integer pageSize);
} 