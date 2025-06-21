package com.example.my_backend_1.controller;

import com.example.my_backend_1.dto.ApiResponse;
import com.example.my_backend_1.dto.UserPurchaseStatsDTO;
import com.example.my_backend_1.service.StatisticsService;
import com.example.my_backend_1.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;

@RestController
@RequestMapping("/users/statistics")
public class UserStatisticsController {
    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/purchases")
    public ApiResponse<UserPurchaseStatsDTO> getUserPurchaseStats(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate start_date,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end_date) {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        LocalDateTime start = start_date == null ? LocalDateTime.of(2000, 1, 1, 0, 0) : start_date.atStartOfDay();
        LocalDateTime end = end_date == null ? LocalDateTime.now() : end_date.atTime(LocalTime.MAX);
        return ApiResponse.success("获取成功", statisticsService.getUserPurchaseStats(start, end));
    }
} 