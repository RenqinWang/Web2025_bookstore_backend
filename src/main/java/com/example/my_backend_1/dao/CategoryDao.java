package com.example.my_backend_1.dao;

import com.example.my_backend_1.entity.Category;
import java.util.List;
import java.util.Optional;

public interface CategoryDao {
    // 基本CRUD操作
    Category save(Category category);
    Optional<Category> findById(Integer id);
    Optional<Category> findByName(String name);
    List<Category> findAll();
    void deleteById(Integer id);
    
    // 特定业务查询
    boolean existsByName(String name);
} 