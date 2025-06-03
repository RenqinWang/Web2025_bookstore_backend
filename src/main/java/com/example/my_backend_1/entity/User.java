package com.example.my_backend_1.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(unique = true, nullable = false, length = 64)
    private String username;

    @Column(nullable = false, length = 64)
    private String name;

    @Column(length = 512, columnDefinition = "VARCHAR(512) DEFAULT 'https://i.postimg.cc/859hN3XF/default-user.jpg'")
    private String avatar = "https://i.postimg.cc/859hN3XF/default-user.jpg";

    @Column(length = 20, columnDefinition = "VARCHAR(20) DEFAULT 'user'")
    private String role = "user";

    @Column(unique = true, nullable = false, length = 255)
    private String email;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(length = 20, columnDefinition = "VARCHAR(20) DEFAULT 'active'")
    private String status = "active";

    public User() {}

    public User(String username, String name, String email) {
        this.username = username;
        this.name = name;
        this.email = email;
    }

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<CartItem> cartItems = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Favorite> favorites = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Order> orders = new ArrayList<>();
}
