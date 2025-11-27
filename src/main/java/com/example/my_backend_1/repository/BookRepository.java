package com.example.my_backend_1.repository;

import com.example.my_backend_1.entity.Book;
import com.example.my_backend_1.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Integer> {
    // 根据标题模糊搜索（只查询active状态的书籍）
    Page<Book> findByTitleContainingIgnoreCaseAndStatus(String title, Book.BookStatus status, Pageable pageable);

    // 根据作者模糊搜索（只查询active状态的书籍）
    Page<Book> findByAuthorContainingIgnoreCaseAndStatus(String author, Book.BookStatus status, Pageable pageable);

    // 根据分类查询（只查询active状态的书籍）
    Page<Book> findByCategoryAndStatus(Category category, Book.BookStatus status, Pageable pageable);

    // 查询所有active状态的书籍
    Page<Book> findByStatus(Book.BookStatus status, Pageable pageable);

        // 根据ID集合查询书籍
        List<Book> findByIdIn(List<Integer> ids);

    // 复合查询：根据标题或作者及分类查询（只查询active状态的书籍）
    @Query("SELECT b FROM Book b WHERE " +
            "(:query IS NULL OR " +
            "LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(b.author) LIKE LOWER(CONCAT('%', :query, '%'))) " +
            "AND (:categoryId IS NULL OR b.category.id = :categoryId) " +
            "AND b.status = :status")
    Page<Book> searchBooks(
            @Param("query") String query,
            @Param("categoryId") Integer categoryId,
            @Param("status") Book.BookStatus status,
            Pageable pageable);
}

