// src/main/java/com/example/my_backend_1/entity/Book.java
package com.example.my_backend_1.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 64)
    private String title;

    @Column(nullable = false, length = 64)
    private String author;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "cover_url", length = 512)
    private String coverUrl;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(precision = 3, scale = 1, columnDefinition = "DECIMAL(3,1) DEFAULT 0.0")
    private BigDecimal rating = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @OneToMany(mappedBy = "book")
    private Set<CartItem> cartItems = new HashSet<>();

    @OneToMany(mappedBy = "book")
    private Set<Favorite> favorites = new HashSet<>();

    @OneToMany(mappedBy = "book")
    private Set<OrderItem> orderItems = new HashSet<>();

    @Column(nullable = false)
    private Integer stock = 100;

    @Column(length = 32, unique = true)
    private String isbn;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookStatus status = BookStatus.ACTIVE;

    public Book() {
    }

    public enum BookStatus {
        ACTIVE, DISABLED
    }
}