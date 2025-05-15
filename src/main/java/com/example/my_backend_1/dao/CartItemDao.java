package com.example.my_backend_1.dao;

import com.example.my_backend_1.entity.Book;
import com.example.my_backend_1.entity.CartItem;
import com.example.my_backend_1.entity.User;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CartItemDao {
    // 基本CRUD操作
    CartItem save(CartItem cartItem);
    Optional<CartItem> findById(Integer id);
    void deleteById(Integer id);
    
    // 特定业务查询
    List<CartItem> findByUser(User user);
    Optional<CartItem> findByUserAndBook(User user, Book book);
    boolean existsByUserAndBook(User user, Book book);
    
    // 计算购物车统计信息
    Integer countItemsQuantityByUser(User user);
    BigDecimal calculateTotalAmountByUser(User user);
    
    // 清空购物车
    void deleteByUser(User user);
} 