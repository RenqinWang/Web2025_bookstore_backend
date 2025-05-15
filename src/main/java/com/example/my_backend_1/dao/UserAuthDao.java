// src/main/java/com/example/my_backend_1/dao/UserAuthDao.java
package com.example.my_backend_1.dao;

import com.example.my_backend_1.entity.UserAuth;
import java.util.Optional;

public interface UserAuthDao {
    UserAuth save(UserAuth userAuth);
    Optional<UserAuth> findByUsername(String username);
    void deleteByUsername(String username);
}