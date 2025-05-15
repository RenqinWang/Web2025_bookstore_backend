package com.example.my_backend_1.controller;

import com.example.my_backend_1.dto.BookDto;
import com.example.my_backend_1.service.BookService;
import com.example.my_backend_1.utils.ResponseUtils;
import com.example.my_backend_1.utils.ResponseUtils.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    @Autowired
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    /**
     * 获取书籍列表，支持分页、搜索和分类过滤
     * @param query 搜索关键词
     * @param categoryId 分类ID
     * @param page 页码，默认1
     * @param pageSize 每页数量，默认12
     * @return 书籍列表响应
     */
    @GetMapping
    public ApiResponse<Map<String, Object>> getBooks(
            @RequestParam(required = false) String query,
            @RequestParam(name = "category_id", required = false) Integer categoryId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(name = "page_size", defaultValue = "12") int pageSize) {

        Page<BookDto> booksPage;
        
        // 根据不同的查询条件选择不同的查询方法
        if (query != null && !query.trim().isEmpty()) {
            // 搜索查询
            booksPage = bookService.searchBooks(query, categoryId, page, pageSize);
        } else if (categoryId != null) {
            // 按分类查询
            booksPage = bookService.findByCategory(categoryId, page, pageSize);
        } else {
            // 查询所有
            booksPage = bookService.findAllPaged(page, pageSize);
        }
        
        // 构建响应数据
        Map<String, Object> response = new HashMap<>();
        response.put("total", booksPage.getTotalElements());
        response.put("page", page);
        response.put("page_size", pageSize);
        response.put("books", booksPage.getContent());
        
        return ResponseUtils.success(response, "获取成功");
    }

    /**
     * 获取单本书籍的详细信息
     * @param id 书籍ID
     * @return 书籍详情响应
     */
    @GetMapping("/{id}")
    public ApiResponse<BookDto> getBookById(@PathVariable Integer id) {
        Optional<BookDto> bookDtoOpt = bookService.findById(id);
        
        if (bookDtoOpt.isEmpty()) {
            return ResponseUtils.error(404, "书籍不存在");
        }
        
        return ResponseUtils.success(bookDtoOpt.get(), "获取成功");
    }
} 