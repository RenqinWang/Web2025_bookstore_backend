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
}