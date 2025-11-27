package com.example.my_backend_1.dao;

import com.example.my_backend_1.entity.Book;
import com.example.my_backend_1.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface BookDao {
    // 基本CRUD操作
    Book save(Book book);
    Optional<Book> findById(Integer id);
    List<Book> findAll();
    void deleteById(Integer id);
    
    // 软删除：将书籍状态设置为DISABLED
    void softDeleteById(Integer id);
    
    // 分页查询所有active状态的书籍
    Page<Book> findAllPaged(Pageable pageable);
    
    // 根据标题或作者搜索active状态的书籍
    Page<Book> searchBooks(String query, Integer categoryId, Pageable pageable);
    
    // 根据分类查询active状态的书籍
    Page<Book> findByCategory(Category category, Pageable pageable);

    // 根据ID集合查询书籍
    List<Book> findByIds(List<Integer> ids);
} 