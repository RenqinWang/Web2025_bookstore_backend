package com.example.my_backend_1.controller;

import com.example.my_backend_1.dto.ApiResponse;
import com.example.my_backend_1.dto.OrderDto;
import com.example.my_backend_1.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/orders")
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {
    
    private final OrderService orderService;
    
    @Autowired
    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    @GetMapping
    public ApiResponse<Map<String, Object>> getAllOrders(
            @RequestParam(required = false) String status,
            @RequestParam(name = "book_title", required = false) String bookTitle,
            @RequestParam(name = "start_date", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(name = "end_date", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(name = "page_size", defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String query) {
        
        // 转换日期格式
        LocalDateTime startDateTime = startDate == null ? null : startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate == null ? null : endDate.atTime(LocalTime.MAX);
        
        // 获取订单数据
        Page<OrderDto> ordersPage = orderService.getAllOrders(status, bookTitle, startDateTime, endDateTime, query, page, pageSize);
        
        // 组装返回数据
        Map<String, Object> response = new HashMap<>();
        response.put("total", ordersPage.getTotalElements());
        response.put("page", page);
        response.put("page_size", pageSize);
        response.put("orders", ordersPage.getContent());
        
        return ApiResponse.success("获取成功", response);
    }
} 