// src/main/java/com/example/my_backend_1/repository/FavoriteRepository.java
package com.example.my_backend_1.repository;

import com.example.my_backend_1.entity.Book;
import com.example.my_backend_1.entity.Favorite;
import com.example.my_backend_1.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Integer> {
    // 查询用户的所有收藏，支持分页
    Page<Favorite> findByUser(User user, Pageable pageable);

    // 查询用户是否收藏了特定书籍
    Optional<Favorite> findByUserAndBook(User user, Book book);

    // 检查用户是否收藏了特定书籍
    boolean existsByUserAndBook(User user, Book book);
    boolean existsByUserAndBook_Id(User user, Integer bookId);

    // 删除用户对特定书籍的收藏
    void deleteByUserAndBook(User user, Book book);
}