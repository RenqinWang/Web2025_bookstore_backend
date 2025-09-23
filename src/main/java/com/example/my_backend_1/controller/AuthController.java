package com.example.my_backend_1.controller;

import com.example.my_backend_1.dto.ApiResponse;
import com.example.my_backend_1.dto.LoginRequest;
import com.example.my_backend_1.dto.UserDto;
import com.example.my_backend_1.dto.UserRegistrationDto;
import com.example.my_backend_1.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.WebAttributes;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.WebApplicationContext;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    @Autowired
    WebApplicationContext webApplicationContext;

    @Autowired
    public AuthController(AuthenticationManager authenticationManager, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserDto>> login(@RequestBody LoginRequest loginRequest, HttpServletRequest request, HttpServletResponse response) {
        // 先获取用户信息，检查status
        UserDto userDto = userService.getUserByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found."));
        if ("disabled".equalsIgnoreCase(userDto.getStatus())) {
            return ResponseEntity.badRequest().body(ApiResponse.error(403, "用户已被禁用，无法登录"));
        }
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
        );
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response); // 保存会话

        userService.start();

        // 登录成功后返回用户信息
        return ResponseEntity.ok(ApiResponse.success("登录成功", userDto));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserDto>> registerUser(@RequestBody UserRegistrationDto registrationDto) {
        try {
            UserDto registeredUser = userService.registerUser(registrationDto);
            return ResponseEntity.ok(ApiResponse.success("注册成功", registeredUser));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(400, e.getMessage()));
        }
    }

     @PostMapping("/logout")
     public ResponseEntity<ApiResponse<Long>> logout(HttpServletRequest request, HttpServletResponse response) {
        long duration = userService.stop();
         Authentication auth = SecurityContextHolder.getContext().getAuthentication();
         if (auth != null) {
             new SecurityContextLogoutHandler().logout(request, response, auth);
         }
         // 3. 使HTTP会话无效
         HttpSession session = request.getSession(false); // false表示如果会话不存在，则不创建新会话
         if (session != null) {
             session.invalidate();
         }

         // 4. (可选但推荐) 清除前端的 JSESSIONID cookie
         Cookie cookie = new Cookie("JSESSIONID", null);
         cookie.setPath("/");
         cookie.setHttpOnly(true);
         cookie.setMaxAge(0);
         response.addCookie(cookie);

         SecurityContextHolder.clearContext();
         return ResponseEntity.ok(ApiResponse.success("登出成功", duration));
     }
}