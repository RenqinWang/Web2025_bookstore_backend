// src/main/java/com/example/my_backend_1/repository/OrderItemRepository.java
package com.example.my_backend_1.repository;

import com.example.my_backend_1.entity.Order;
import com.example.my_backend_1.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Integer> {
    // 查询订单的所有订单项
    List<OrderItem> findByOrder(Order order);

    // 计算订单中的商品总数
    @Query("SELECT SUM(oi.quantity) FROM OrderItem oi WHERE oi.order = :order")
    Integer countItemsQuantityByOrder(@Param("order") Order order);

    // 统计指定时间范围内每本书的销量
    @Query("SELECT oi.book.id, SUM(oi.quantity) as soldQuantity FROM OrderItem oi WHERE oi.order.createdAt >= :startDate AND oi.order.createdAt <= :endDate GROUP BY oi.book.id ORDER BY soldQuantity DESC")
    List<Object[]> findBestSellers(@Param("startDate") java.time.LocalDateTime startDate, @Param("endDate") java.time.LocalDateTime endDate);

    // 统计指定用户在时间范围内每本书的购买数量
    @Query("SELECT oi.book.id, SUM(oi.quantity) as quantity FROM OrderItem oi WHERE oi.order.user.id = :userId AND oi.order.createdAt >= :startDate AND oi.order.createdAt <= :endDate GROUP BY oi.book.id")
    List<Object[]> findUserBookPurchaseStats(@Param("userId") Integer userId, @Param("startDate") java.time.LocalDateTime startDate, @Param("endDate") java.time.LocalDateTime endDate);

    // 统计指定用户在时间范围内购书总本数和总金额
    @Query("SELECT SUM(oi.quantity), SUM(oi.price * oi.quantity) FROM OrderItem oi WHERE oi.order.user.id = :userId AND oi.order.createdAt >= :startDate AND oi.order.createdAt <= :endDate")
    Object[] findUserTotalPurchase(@Param("userId") Integer userId, @Param("startDate") java.time.LocalDateTime startDate, @Param("endDate") java.time.LocalDateTime endDate);
}