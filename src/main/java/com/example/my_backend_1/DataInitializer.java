package com.example.my_backend_1;

import com.example.my_backend_1.entity.User;
import com.example.my_backend_1.entity.UserAuth;
import com.example.my_backend_1.repository.UserAuthRepository;
import com.example.my_backend_1.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final UserAuthRepository userAuthRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public DataInitializer(UserRepository userRepository,
                           UserAuthRepository userAuthRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userAuthRepository = userAuthRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        String adminUser = "admin";
        Optional<User> existingAdminUser = userRepository.findByUsername(adminUser);
        if (existingAdminUser.isEmpty()) {
            logger.info("Admin user not found. Creating Admin user...");

            // 创建User实体
            User newAdminUser = new User();
            newAdminUser.setUsername(adminUser);
            newAdminUser.setName("admin");
            newAdminUser.setEmail("admin@example.com");
            newAdminUser.setRole("admin");
            newAdminUser.setAvatar("https://i.postimg.cc/FRH8b8zG/default-admin.jpg");
            newAdminUser.setBio("你好！");

            // 先保存User实体
            User savedAdminUser = userRepository.save(newAdminUser);

            // 创建UserAuth并设置关联的User实体
            UserAuth adminUserAuth = new UserAuth();
            adminUserAuth.setUsername(savedAdminUser.getUsername());
            adminUserAuth.setPassword(passwordEncoder.encode("admin"));
            adminUserAuth.setUser(savedAdminUser);

            // 保存UserAuth实体
            userAuthRepository.save(adminUserAuth);
            logger.info("Admin user created successfully.");
        } else {
            logger.info("Admin user already exists.");
        }
    }
}
