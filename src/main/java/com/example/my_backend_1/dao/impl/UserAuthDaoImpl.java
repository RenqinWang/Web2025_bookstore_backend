// src/main/java/com/example/my_backend_1/dao/impl/UserAuthDaoImpl.java
package com.example.my_backend_1.dao.impl;

import com.example.my_backend_1.dao.UserAuthDao;
import com.example.my_backend_1.entity.UserAuth;
import com.example.my_backend_1.repository.UserAuthRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserAuthDaoImpl implements UserAuthDao {

    private final UserAuthRepository userAuthRepository;

    @Autowired
    public UserAuthDaoImpl(UserAuthRepository userAuthRepository) {
        this.userAuthRepository = userAuthRepository;
    }

    @Override
    public UserAuth save(UserAuth userAuth) {
        return userAuthRepository.save(userAuth);
    }

    @Override
    public Optional<UserAuth> findByUsername(String username) {
        return userAuthRepository.findByUsername(username);
    }

    @Override
    public void deleteByUsername(String username) {
        userAuthRepository.findByUsername(username)
                .ifPresent(userAuth -> userAuthRepository.delete(userAuth));
    }
}