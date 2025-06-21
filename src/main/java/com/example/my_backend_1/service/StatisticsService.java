package com.example.my_backend_1.service;

import java.util.List;
import java.util.Map;
import com.example.my_backend_1.dto.UserPurchaseStatsDTO;

public interface StatisticsService {
    List<Map<String, Object>> getBestSellers(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate, int limit);
    List<Map<String, Object>> getTopUsers(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate, int limit);
    UserPurchaseStatsDTO getUserPurchaseStats(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
} 