package com.example.my_backend_1.service;

import com.example.my_backend_1.dao.UserDao;
import com.example.my_backend_1.dao.UserAuthDao;
import com.example.my_backend_1.dto.UserDto;
import com.example.my_backend_1.dto.UserRegistrationDto;
import com.example.my_backend_1.dto.UserUpdateDto;
import com.example.my_backend_1.entity.User;
import com.example.my_backend_1.entity.UserAuth;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Scope(value = "session", proxyMode = ScopedProxyMode.TARGET_CLASS)
public class UserService {

    private final UserDao userDao;
    private final UserAuthDao userAuthDao;
    private final PasswordEncoder passwordEncoder;
    private final Path avatarStorageLocation = Paths.get("uploads/avatars").toAbsolutePath().normalize();
    private Instant startTime;

    @Autowired
    public UserService(UserDao userDao, UserAuthDao userAuthDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.userAuthDao = userAuthDao;
        this.passwordEncoder = passwordEncoder;
        try {
            Files.createDirectories(this.avatarStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create avatar storage directory.", ex);
        }
    }

    @Transactional
    public void start() {
        this.startTime = Instant.now();
        System.out.println("Session timer started at: " + this.startTime);
    }

    @Transactional
    public long stop() {
        if (this.startTime == null) {
            return 0;
        }
        Instant endTime = Instant.now();
        System.out.println("Session timer ended at: " + endTime);
        return Duration.between(this.startTime, endTime).getSeconds();
    }

    @Transactional
    public UserDto registerUser(UserRegistrationDto registrationDto) {
        if (userDao.existsByUsername(registrationDto.getUsername())) {
            throw new RuntimeException("Error: Username is already taken!");
        }
        if (userDao.existsByEmail(registrationDto.getEmail())) {
            throw new RuntimeException("Error: Email is already in use!");
        }

        User user = new User();
        user.setUsername(registrationDto.getUsername());
        user.setName(registrationDto.getName());
        user.setEmail(registrationDto.getEmail());
        user.setRole("user");
        user.setStatus("active");
        User savedUser = userDao.save(user);

        UserAuth userAuth = new UserAuth();
        userAuth.setUsername(savedUser.getUsername());
        userAuth.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
        userAuth.setUser(savedUser);
        userAuthDao.save(userAuth);

        return convertToDto(savedUser);
    }

    public Optional<UserDto> getUserByUsername(String username) {
        return userDao.findByUsername(username).map(this::convertToDto);
    }


    public Optional<UserDto> getUserById(Integer id) {
        return userDao.findById(id).map(this::convertToDto);
    }

    /**
     * 检查当前用户是否有权限修改指定ID的用户
     */
    public boolean canModifyUser(UserDetails userDetails, Integer userId) {
        // 管理员可以修改任何用户
        if (userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return true;
        }
        
        // 普通用户只能修改自己
        Optional<User> userOpt = userDao.findByUsername(userDetails.getUsername());
        return userOpt.isPresent() && userOpt.get().getId().equals(userId);
    }

    @Transactional
    public UserDto updateUser(Integer id, UserUpdateDto updateDto) {
        User user = userDao.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        
        if (updateDto.getName() != null) {
            user.setName(updateDto.getName());
        }
        
        if (updateDto.getEmail() != null) {
            if (!user.getEmail().equals(updateDto.getEmail()) && userDao.existsByEmail(updateDto.getEmail())) {
                throw new RuntimeException("Error: Email is already in use!");
            }
            user.setEmail(updateDto.getEmail());
        }
        
        if (updateDto.getBio() != null) {
            user.setBio(updateDto.getBio());
        }
        
        User updatedUser = userDao.save(user);
        return convertToDto(updatedUser);
    }

    @Transactional
    public String uploadAvatar(Integer id, MultipartFile avatarFile) throws IOException {
        User user = userDao.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        
        if (avatarFile.isEmpty()) {
            throw new RuntimeException("Failed to store empty file.");
        }

        String originalFileName = avatarFile.getOriginalFilename();
        String fileExtension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }
        
        String uniqueFileName = "user_" + user.getId() + "_" + UUID.randomUUID().toString() + fileExtension;
        Path targetLocation = this.avatarStorageLocation.resolve(uniqueFileName);
        Files.copy(avatarFile.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
        
        String avatarUrl = "/api/users/avatars/" + uniqueFileName;
        user.setAvatar(avatarUrl);
        userDao.save(user);
        
        return avatarUrl;
    }

    @Transactional
    public void changePassword(Integer id, String oldPassword, String newPassword) {
        User user = userDao.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        
        UserAuth userAuth = userAuthDao.findByUsername(user.getUsername())
                .orElseThrow(() -> new RuntimeException("User authentication details not found."));
        
        if (!passwordEncoder.matches(oldPassword, userAuth.getPassword())) {
            throw new RuntimeException("Incorrect old password.");
        }
        
        userAuth.setPassword(passwordEncoder.encode(newPassword));
        userAuthDao.save(userAuth);
    }

    public List<UserDto> getAllUsers() {
        List<User> users = userDao.findAll();
        return users.stream().map(this::convertToDto).toList();
    }

    @Transactional
    public void deleteUser(Integer id) {
        userDao.deleteById(id);
    }

    @Transactional
    public UserDto adminUpdateUser(Integer id, UserUpdateDto updateDto) {
        User user = userDao.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        if (updateDto.getName() != null) {
            user.setName(updateDto.getName());
        }
        if (updateDto.getEmail() != null) {
            if (!user.getEmail().equals(updateDto.getEmail()) && userDao.existsByEmail(updateDto.getEmail())) {
                throw new RuntimeException("Error: Email is already in use!");
            }
            user.setEmail(updateDto.getEmail());
        }
        if (updateDto.getBio() != null) {
            user.setBio(updateDto.getBio());
        }
        if (updateDto.getRole() != null) {
            user.setRole(updateDto.getRole());
        }
        if (updateDto.getStatus() != null) {
            user.setStatus(updateDto.getStatus());
        }
        User updatedUser = userDao.save(user);
        return convertToDto(updatedUser);
    }

    @Transactional
    public UserDto disableUser(Integer id) {
        User user = userDao.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        user.setStatus("disabled");
        userDao.save(user);
        return convertToDto(user);
    }

    @Transactional
    public UserDto enableUser(Integer id) {
        User user = userDao.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        user.setStatus("active");
        userDao.save(user);
        return convertToDto(user);
    }

    private UserDto convertToDto(User user) {
        UserDto userDto = new UserDto();
        BeanUtils.copyProperties(user, userDto);
        return userDto;
    }
}