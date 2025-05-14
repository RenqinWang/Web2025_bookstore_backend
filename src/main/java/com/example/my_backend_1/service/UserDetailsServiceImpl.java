package com.example.my_backend_1.service;

import com.example.my_backend_1.entity.UserAuth;
import com.example.my_backend_1.repository.UserAuthRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserAuthRepository userAuthRepository;
    // private final com.example.mybackend1.repository.UserRepository appUserRepository; // 如果需要从 User 表获取角色等信息

    @Autowired
    public UserDetailsServiceImpl(UserAuthRepository userAuthRepository /*, com.example.mybackend1.repository.UserRepository appUserRepository*/) {
        this.userAuthRepository = userAuthRepository;
        // this.appUserRepository = appUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAuth userAuth = userAuthRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        // com.example.mybackend1.entity.User appUser = appUserRepository.findByUsername(username)
        //         .orElseThrow(() -> new UsernameNotFoundException("User details not found for username: " + username));

        return User.builder()
                .username(userAuth.getUsername())
                .password(userAuth.getPassword())
                .authorities(new ArrayList<>()) // 简化：不设置具体权限，仅用于认证
                // .roles(appUser.getRole().toUpperCase()) // 如果需要角色
                .build();
    }
}