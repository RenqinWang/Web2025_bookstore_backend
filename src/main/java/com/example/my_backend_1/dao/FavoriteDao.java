package com.example.my_backend_1.dao;

import com.example.my_backend_1.entity.Book;
import com.example.my_backend_1.entity.Favorite;
import com.example.my_backend_1.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface FavoriteDao {
    // 基本CRUD操作
    Favorite save(Favorite favorite);
    Optional<Favorite> findById(Integer id);
    void deleteById(Integer id);
    
    // 特定业务查询
    Page<Favorite> findByUser(User user, Pageable pageable);
    Optional<Favorite> findByUserAndBook(User user, Book book);
    boolean existsByUserAndBook(User user, Book book);
    boolean existsByUserAndBookId(User user, Integer bookId);
    
    // 删除收藏
    void deleteByUserAndBook(User user, Book book);
} 