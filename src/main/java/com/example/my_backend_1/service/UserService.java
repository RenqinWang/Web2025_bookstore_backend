package com.example.my_backend_1.service;

import com.example.my_backend_1.dto.UserDto;
import com.example.my_backend_1.dto.UserRegistrationDto;
import com.example.my_backend_1.dto.UserUpdateDto;
import com.example.my_backend_1.entity.User;
import com.example.my_backend_1.entity.UserAuth;
import com.example.my_backend_1.repository.UserAuthRepository;
import com.example.my_backend_1.repository.UserRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserAuthRepository userAuthRepository;
    private final PasswordEncoder passwordEncoder;
    private final Path avatarStorageLocation = Paths.get("uploads/avatars").toAbsolutePath().normalize();

    @Autowired
    public UserService(UserRepository userRepository, UserAuthRepository userAuthRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userAuthRepository = userAuthRepository;
        this.passwordEncoder = passwordEncoder;
        try {
            Files.createDirectories(this.avatarStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create avatar storage directory.", ex);
        }
    }

    @Transactional
    public UserDto registerUser(UserRegistrationDto registrationDto) {
        if (userRepository.existsByUsername(registrationDto.getUsername())) {
            throw new RuntimeException("Error: Username is already taken!");
        }
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new RuntimeException("Error: Email is already in use!");
        }

        User user = new User();
        user.setUsername(registrationDto.getUsername());
        user.setName(registrationDto.getName());
        user.setEmail(registrationDto.getEmail());
        user.setRole("user");
        User savedUser = userRepository.save(user);

        UserAuth userAuth = new UserAuth();
        userAuth.setUsername(savedUser.getUsername());
        userAuth.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
        userAuth.setUser(savedUser);
        userAuthRepository.save(userAuth);

        return convertToDto(savedUser);
    }

    public Optional<UserDto> getUserByUsername(String username) {
        return userRepository.findByUsername(username).map(this::convertToDto);
    }

    public Optional<UserDto> getUserById(Integer id) {
        return userRepository.findById(id).map(this::convertToDto);
    }

    @Transactional
    public UserDto updateUser(Integer id, UserUpdateDto updateDto, String currentUsername) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        if (!user.getUsername().equals(currentUsername)) {
            throw new RuntimeException("Unauthorized to update this user's information.");
        }
        if (updateDto.getName() != null) user.setName(updateDto.getName());
        if (updateDto.getEmail() != null) {
            if (!user.getEmail().equals(updateDto.getEmail()) && userRepository.existsByEmail(updateDto.getEmail())) {
                throw new RuntimeException("Error: Email is already in use!");
            }
            user.setEmail(updateDto.getEmail());
        }
        if (updateDto.getBio() != null) user.setBio(updateDto.getBio());
        User updatedUser = userRepository.save(user);
        return convertToDto(updatedUser);
    }

    @Transactional
    public String updateUserAvatar(Integer id, MultipartFile avatarFile, String currentUsername) throws IOException {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        if (!user.getUsername().equals(currentUsername)) {
            throw new RuntimeException("Unauthorized to update this user's avatar.");
        }
        if (avatarFile.isEmpty()) throw new RuntimeException("Failed to store empty file.");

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
        userRepository.save(user);
        return avatarUrl;
    }

    @Transactional
    public void changePassword(Integer id, String oldPassword, String newPassword, String currentUsername) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        if (!user.getUsername().equals(currentUsername)) {
            throw new RuntimeException("Unauthorized to change this user's password.");
        }
        UserAuth userAuth = userAuthRepository.findByUsername(user.getUsername())
                .orElseThrow(() -> new RuntimeException("User authentication details not found."));
        if (!passwordEncoder.matches(oldPassword, userAuth.getPassword())) {
            throw new RuntimeException("Incorrect old password.");
        }
        userAuth.setPassword(passwordEncoder.encode(newPassword));
        userAuthRepository.save(userAuth);
    }

    private UserDto convertToDto(User user) {
        UserDto userDto = new UserDto();
        BeanUtils.copyProperties(user, userDto);
        return userDto;
    }
}