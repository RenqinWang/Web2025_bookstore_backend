package com.example.my_backend_1;

import com.example.my_backend_1.entity.User;
import com.example.my_backend_1.entity.UserAuth;
import com.example.my_backend_1.repository.UserAuthRepository;
import com.example.my_backend_1.repository.UserRepository;
import com.example.my_backend_1.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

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
        String adminUSer = "admin";
        if (!userRepository.findByUsername(adminUSer).isPresent()) {
            logger.info("Admin user not found. Creating Admin user...");

            // 创建User实体
            User adminUser = new User();
            adminUser.setUsername(adminUSer);
            adminUser.setName("admin");
            adminUser.setEmail("admin@example.com");
            adminUser.setRole("admin");
            adminUser.setAvatar("https://i.postimg.cc/FRH8b8zG/default-admin.jpg");
            adminUser.setBio("你好！");

            User savedAdminUser = userRepository.save(adminUser);

            UserAuth adminUSerAuth = new UserAuth();
            adminUSerAuth.setUsername(savedAdminUser.getUsername());
            String adminPassword = passwordEncoder.encode("admin");
            adminUSerAuth.setPassword(adminPassword);
            adminUSerAuth.setUser(savedAdminUser);

            userAuthRepository.save(adminUSerAuth);
            logger.info("Admin user created.");

        } else {
            logger.info("Admin user already exists. Updating Admin user...");
        }
    }
}
