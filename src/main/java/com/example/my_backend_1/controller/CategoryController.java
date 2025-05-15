package com.example.my_backend_1.controller;

import com.example.my_backend_1.dto.CategoryDto;
import com.example.my_backend_1.service.CategoryService;
import com.example.my_backend_1.utils.ResponseUtils;
import com.example.my_backend_1.utils.ResponseUtils.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    @Autowired
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * 获取所有书籍分类
     * @return 分类列表响应
     */
    @GetMapping
    public ApiResponse<List<CategoryDto>> getAllCategories() {
        List<CategoryDto> categories = categoryService.findAll();
        return ResponseUtils.success(categories, "获取成功");
    }
} 