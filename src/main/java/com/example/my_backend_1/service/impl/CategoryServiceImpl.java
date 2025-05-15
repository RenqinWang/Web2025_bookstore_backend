package com.example.my_backend_1.service.impl;

import com.example.my_backend_1.dao.CategoryDao;
import com.example.my_backend_1.dto.CategoryDto;
import com.example.my_backend_1.entity.Category;
import com.example.my_backend_1.service.CategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryDao categoryDao;

    @Autowired
    public CategoryServiceImpl(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    @Override
    public CategoryDto save(CategoryDto categoryDto) {
        Category category = convertToEntity(categoryDto);
        Category savedCategory = categoryDao.save(category);
        return convertToDto(savedCategory);
    }

    @Override
    public Optional<CategoryDto> findById(Integer id) {
        return categoryDao.findById(id)
                .map(this::convertToDto);
    }

    @Override
    public List<CategoryDto> findAll() {
        return categoryDao.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Integer id) {
        categoryDao.deleteById(id);
    }

    // 辅助方法：将实体转换为DTO
    private CategoryDto convertToDto(Category category) {
        CategoryDto categoryDto = new CategoryDto();
        BeanUtils.copyProperties(category, categoryDto);
        return categoryDto;
    }

    // 辅助方法：将DTO转换为实体
    private Category convertToEntity(CategoryDto categoryDto) {
        Category category = new Category();
        BeanUtils.copyProperties(categoryDto, category);
        return category;
    }
} 