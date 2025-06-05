package com.example.my_backend_1.service;

import com.example.my_backend_1.dao.UserAuthDao;
import com.example.my_backend_1.entity.UserAuth;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserAuthDao userAuthDao;

    @Autowired
    public UserDetailsServiceImpl(UserAuthDao userAuthDao) {
        this.userAuthDao = userAuthDao;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAuth userAuth = userAuthDao.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
        
//        if (userAuth. != null && userAuth.getStatus().equals("disabled")) {
//            throw new UsernameNotFoundException("用户已被禁用");
//        }
        
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + userAuth.getUser().getRole().toUpperCase());
        
        return new User(
                userAuth.getUsername(),
                userAuth.getPassword(),
                Collections.singletonList(authority)
        );
    }
}