package com.example.my_backend_1.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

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

    @Column(length = 255, columnDefinition = "VARCHAR(255) DEFAULT 'https://i.postimg.cc/859hN3XF/default-user.jpg'")
    private String avatar = "https://i.postimg.cc/859hN3XF/default-user.jpg";

    @Column(length = 20, columnDefinition = "VARCHAR(20) DEFAULT 'user'")
    private String role = "user";

    @Column(unique = true, nullable = false, length = 64)
    private String email;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String bio;

    public User() {}

    public User(String username, String name, String email) {
        this.username = username;
        this.name = name;
        this.email = email;
    }

}
