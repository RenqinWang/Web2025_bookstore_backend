// src/main/java/com/example/my_backend_1/entity/Order.java
package com.example.my_backend_1.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 20)
    private String status = "待支付";

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "contact_name", nullable = false, length = 64)
    private String contactName;

    @Column(name = "contact_phone", nullable = false, length = 64)
    private String contactPhone;

    @Column(name = "shipping_address", nullable = false, columnDefinition = "TEXT")
    private String shippingAddress;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    public Order() {
    }

    // 添加订单项并更新总金额
    public void addOrderItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
        // 更新总金额
        // this.totalAmount = this.totalAmount.add(
        //         item.getPrice().multiply(new BigDecimal(item.getQuantity())));
    }

    // 移除订单项并更新总金额
    public void removeOrderItem(OrderItem item) {
        items.remove(item);
        item.setOrder(null);
        // 更新总金额
        // this.totalAmount = this.totalAmount.subtract(
        //         item.getPrice().multiply(new BigDecimal(item.getQuantity())));
    }

    @Transient
    public BigDecimal getTotalAmount() {
        if (items == null) return BigDecimal.ZERO;
        return items.stream()
            .map(item -> item.getPrice().multiply(new java.math.BigDecimal(item.getQuantity())))
            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
    }
}