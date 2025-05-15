package com.example.my_backend_1.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "user_auth")
public class UserAuth {
    @Id
    @Column(length = 64)
    private String username;

    @Column(nullable = false, length = 64)
    private String password;

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    public UserAuth() {}

    public UserAuth(String username, String password, User user) {
        this.username = username;
        this.password = password;
        this.user = user;
    }
}

