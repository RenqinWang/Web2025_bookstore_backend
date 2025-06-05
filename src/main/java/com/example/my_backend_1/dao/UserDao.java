package com.example.my_backend_1.dao;

import com.example.my_backend_1.entity.User;
import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserDao {
    // 基本CRUD操作
    User save(User user);
    Optional<User> findById(Integer id);
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    List<User> findAll();
    void deleteById(Integer id);
    
    // 特定业务查询
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
