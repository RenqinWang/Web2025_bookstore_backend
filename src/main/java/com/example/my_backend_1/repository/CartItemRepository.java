// src/main/java/com/example/my_backend_1/repository/CartItemRepository.java
package com.example.my_backend_1.repository;

import com.example.my_backend_1.entity.Book;
import com.example.my_backend_1.entity.CartItem;
import com.example.my_backend_1.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Integer> {
    // 根据用户查询所有购物车项
    List<CartItem> findByUser(User user);

    // 查询特定用户的特定书籍的购物车项
    Optional<CartItem> findByUserAndBook(User user, Book book);

    // 检查特定用户的特定书籍是否已在购物车中
    boolean existsByUserAndBook(User user, Book book);

    // 计算用户购物车中的商品总数
    @Query("SELECT SUM(ci.quantity) FROM CartItem ci WHERE ci.user = :user")
    Integer countItemsQuantityByUser(@Param("user") User user);

    // 计算用户购物车中的商品总金额
    @Query("SELECT SUM(ci.quantity * ci.book.price) FROM CartItem ci WHERE ci.user = :user")
    BigDecimal calculateTotalAmountByUser(@Param("user") User user);

    // 删除特定用户的所有购物车项
    void deleteByUser(User user);
}