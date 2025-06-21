package com.example.my_backend_1.controller;

import com.example.my_backend_1.dto.ApiResponse;
import com.example.my_backend_1.dto.UserDto;
import com.example.my_backend_1.dto.UserUpdateDto;
import com.example.my_backend_1.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {
    private final UserService userService;
    @Autowired
    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserDto>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success("获取成功", userService.getAllUsers()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<UserDto>> updateUser(@PathVariable Integer id, @RequestBody UserUpdateDto updateDto) {
        UserDto updated = userService.adminUpdateUser(id, updateDto);
        return ResponseEntity.ok(ApiResponse.success("修改成功", updated));
    }

    @PostMapping("/{id}/disable")
    public ResponseEntity<ApiResponse<UserDto>> disableUser(@PathVariable Integer id) {
        UserDto user = userService.disableUser(id);
        return ResponseEntity.ok(ApiResponse.success("用户已禁用", user));
    }

    @PostMapping("/{id}/enable")
    public ResponseEntity<ApiResponse<UserDto>> enableUser(@PathVariable Integer id) {
        UserDto user = userService.enableUser(id);
        return ResponseEntity.ok(ApiResponse.success("用户已启用", user));
    }
}

