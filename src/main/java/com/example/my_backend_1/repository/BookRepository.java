package com.example.my_backend_1.repository;

import com.example.my_backend_1.entity.Book;
import com.example.my_backend_1.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends JpaRepository<Book, Integer> {
    // 根据标题模糊搜索
    Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    // 根据作者模糊搜索
    Page<Book> findByAuthorContainingIgnoreCase(String author, Pageable pageable);

    // 根据分类查询
    Page<Book> findByCategory(Category category, Pageable pageable);

    // 复合查询：根据标题或作者及分类查询
    @Query("SELECT b FROM Book b WHERE " +
            "(:query IS NULL OR " +
            "LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(b.author) LIKE LOWER(CONCAT('%', :query, '%'))) " +
            "AND (:categoryId IS NULL OR b.category.id = :categoryId)")
    Page<Book> searchBooks(
            @Param("query") String query,
            @Param("categoryId") Integer categoryId,
            Pageable pageable);
}

