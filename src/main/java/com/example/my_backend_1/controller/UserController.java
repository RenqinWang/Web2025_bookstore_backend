package com.example.my_backend_1.controller;

import com.example.my_backend_1.dto.ApiResponse;
import com.example.my_backend_1.dto.PasswordChangeRequest;
import com.example.my_backend_1.dto.UserDto;
import com.example.my_backend_1.dto.UserUpdateDto;
import com.example.my_backend_1.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/current")
    public ResponseEntity<ApiResponse<UserDto>> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userService.getUserByUsername(username)
                .map(userDto -> ResponseEntity.ok(ApiResponse.success("获取成功", userDto)))
                .orElse(ResponseEntity.status(404).body(ApiResponse.error(404, "用户不存在")));
    }

    /**
     * 更新用户信息
     */
    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<UserDto>> updateUser(
            @PathVariable Integer id,
            @RequestBody UserUpdateDto userUpdateDto,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        // 验证当前用户是否有权限修改此ID的用户
        if (!userService.canModifyUser(userDetails, id)) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "没有权限修改此用户"));
        }
        
        try {
            UserDto updatedUser = userService.updateUser(id, userUpdateDto);
            return ResponseEntity.ok(ApiResponse.success("更新成功", updatedUser));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * 上传用户头像
     */
    @PostMapping("/{id}/avatar")
    public ResponseEntity<ApiResponse<Object>> uploadAvatar(
            @PathVariable Integer id,
            @RequestParam("avatar") MultipartFile avatarFile,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        // 验证当前用户是否有权限修改此ID的用户
        if (!userService.canModifyUser(userDetails, id)) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "没有权限修改此用户"));
        }
        
        try {
            String avatarUrl = userService.uploadAvatar(id, avatarFile);
            return ResponseEntity.ok(ApiResponse.success("上传成功", 
                    java.util.Collections.singletonMap("avatarUrl", avatarUrl)));
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(400, "头像上传失败: " + e.getMessage()));
        }
    }

    /**
     * 修改密码
     */
    @PatchMapping("/{id}/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @PathVariable Integer id,
            @RequestBody PasswordChangeRequest passwordRequest,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        // 验证当前用户是否有权限修改此ID的用户
        if (!userService.canModifyUser(userDetails, id)) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "没有权限修改此用户"));
        }
        
        try {
            userService.changePassword(id, passwordRequest.getOldPassword(), passwordRequest.getNewPassword());
            return ResponseEntity.ok(ApiResponse.success("密码修改成功", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(400, e.getMessage()));
        }
    }
} 