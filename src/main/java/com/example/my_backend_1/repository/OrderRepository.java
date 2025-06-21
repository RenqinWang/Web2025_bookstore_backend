// src/main/java/com/example/my_backend_1/repository/OrderRepository.java
package com.example.my_backend_1.repository;

import com.example.my_backend_1.entity.Order;
import com.example.my_backend_1.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {
    // 查询用户的所有订单，支持分页
    Page<Order> findByUser(User user, Pageable pageable);

    // 根据状态查询用户的订单
    Page<Order> findByUserAndStatus(User user, String status, Pageable pageable);

    // 统计指定时间范围内每个用户的累计消费金额
    @Query("SELECT o.user.id, SUM(oi.price * oi.quantity) as totalAmount FROM Order o JOIN o.items oi WHERE o.createdAt >= :startDate AND o.createdAt <= :endDate GROUP BY o.user.id ORDER BY totalAmount DESC")
    java.util.List<Object[]> findTopUsersByTotalAmount(@Param("startDate") java.time.LocalDateTime startDate, @Param("endDate") java.time.LocalDateTime endDate);
}