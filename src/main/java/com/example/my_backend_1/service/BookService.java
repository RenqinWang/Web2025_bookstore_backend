package com.example.my_backend_1.service;

import com.example.my_backend_1.dto.BookDto;
import com.example.my_backend_1.dto.BookSummaryDto;
import com.example.my_backend_1.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface BookService {
    // 基本CRUD操作
    BookDto save(BookDto bookDto);
    Optional<BookDto> findById(Integer id);
    List<BookDto> findAll();
    void deleteById(Integer id);
    
    // 软删除：将书籍状态设置为DISABLED
    void softDeleteById(Integer id);
    
    // 分页查询所有active状态的书籍
    Page<BookSummaryDto> findAllPaged(int page, int size);
    
    // 搜索active状态的书籍
    Page<BookSummaryDto> searchBooks(String query, Integer categoryId, int page, int size);
    
    // 根据分类查询active状态的书籍
    Page<BookSummaryDto> findByCategory(Integer categoryId, int page, int size);
    
    // 检查书籍是否被指定用户收藏
    boolean isFavoriteByUser(Integer bookId, String username);
} 