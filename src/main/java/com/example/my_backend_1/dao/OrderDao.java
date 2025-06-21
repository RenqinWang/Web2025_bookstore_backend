package com.example.my_backend_1.dao;

import com.example.my_backend_1.entity.Order;
import com.example.my_backend_1.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface OrderDao {
    // 基本CRUD操作
    Order save(Order order);
    Optional<Order> findById(Integer id);
    void deleteById(Integer id);
    
    // 特定业务查询
    Page<Order> findByUser(User user, Pageable pageable);
    Page<Order> findByUserAndStatus(User user, String status, Pageable pageable);

    List<Order> findAll();
}