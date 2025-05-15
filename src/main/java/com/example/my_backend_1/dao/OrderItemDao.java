package com.example.my_backend_1.dao;

import com.example.my_backend_1.entity.Order;
import com.example.my_backend_1.entity.OrderItem;

import java.util.List;
import java.util.Optional;

public interface OrderItemDao {
    // 基本CRUD操作
    OrderItem save(OrderItem orderItem);
    Optional<OrderItem> findById(Integer id);
    void deleteById(Integer id);
    
    // 特定业务查询
    List<OrderItem> findByOrder(Order order);
    Integer countItemsQuantityByOrder(Order order);
} 