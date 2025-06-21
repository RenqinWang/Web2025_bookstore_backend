package com.example.my_backend_1.controller;

import com.example.my_backend_1.dto.ApiResponse;
import com.example.my_backend_1.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/statistics")
@PreAuthorize("hasRole('ADMIN')")
public class AdminStatisticsController {
    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/best-sellers")
    public ApiResponse<List<Map<String, Object>>> getBestSellers(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate start_date,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end_date,
            @RequestParam(defaultValue = "10") int limit) {
        LocalDateTime start = start_date == null ? LocalDateTime.of(2000, 1, 1, 0, 0) : start_date.atStartOfDay();
        LocalDateTime end = end_date == null ? LocalDateTime.now() : end_date.atTime(LocalTime.MAX);
        return ApiResponse.success("获取成功", statisticsService.getBestSellers(start, end, limit));
    }

    @GetMapping("/top-users")
    public ApiResponse<List<Map<String, Object>>> getTopUsers(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate start_date,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end_date,
            @RequestParam(defaultValue = "10") int limit) {
        LocalDateTime start = start_date == null ? LocalDateTime.of(2000, 1, 1, 0, 0) : start_date.atStartOfDay();
        LocalDateTime end = end_date == null ? LocalDateTime.now() : end_date.atTime(LocalTime.MAX);
        return ApiResponse.success("获取成功", statisticsService.getTopUsers(start, end, limit));
    }
} 