package com.example.my_backend_1.service;

import com.example.my_backend_1.dto.CategoryDto;

import java.util.List;
import java.util.Optional;

public interface CategoryService {
    // 基本CRUD操作
    CategoryDto save(CategoryDto categoryDto);
    Optional<CategoryDto> findById(Integer id);
    List<CategoryDto> findAll();
    void deleteById(Integer id);
} 