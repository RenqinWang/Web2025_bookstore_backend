package com.example.my_backend_1.controller;

import com.example.my_backend_1.dto.OrderDto;
import com.example.my_backend_1.dto.OrderItemDto;
import com.example.my_backend_1.dto.OrderRequest;
import com.example.my_backend_1.service.OrderService;
import com.example.my_backend_1.utils.ResponseUtils;
import com.example.my_backend_1.utils.ResponseUtils.ApiResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import com.example.my_backend_1.websocket.SimpleOrderWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;




@RestController
@RequestMapping("/orders")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);
    
    private final OrderService orderService;
    private final KafkaTemplate<String, OrderRequest> kafkaTemplate;
    private final StringHttpMessageConverter stringHttpMessageConverter;
    private final ObjectMapper objectMapper;
    private final SimpleOrderWebSocketHandler simpleOrderWebSocketHandler;


    @Autowired
    public OrderController(OrderService orderService,
                           KafkaTemplate<String, OrderRequest> kafkaTemplate,
                           StringHttpMessageConverter stringHttpMessageConverter,
                           ObjectMapper objectMapper,
                           SimpleOrderWebSocketHandler simpleOrderWebSocketHandler) {
        this.orderService = orderService;
        this.kafkaTemplate = kafkaTemplate;
        this.stringHttpMessageConverter = stringHttpMessageConverter;
        this.objectMapper = objectMapper;
        this.simpleOrderWebSocketHandler = simpleOrderWebSocketHandler;
    }

    /**
     * 创建订单
     * @param orderRequest 订单请求
     * @return 创建结果响应
     */
    @PostMapping
//    public ApiResponse<Map<String, Object>> createOrder(@RequestBody OrderRequest orderRequest) {
//        try {
//            OrderDto createdOrder = orderService.createOrder(orderRequest);
//
//            Map<String, Object> response = new HashMap<>();
//            response.put("order_id", createdOrder.getId());
//            response.put("order_number", createdOrder.getOrderNumber());
//            response.put("total_amount", createdOrder.getTotalAmount());
//            response.put("status", createdOrder.getStatus());
//            response.put("created_at", createdOrder.getCreatedAt());
//
//            return ResponseUtils.success(response, "订单创建成功");
//        } catch (Exception e) {
//            return ResponseUtils.error(e.getMessage());
//        }
//    }

    public ApiResponse<Map<String, Object>> createOrder(@RequestBody OrderRequest orderRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        kafkaTemplate.send("bookstore", "key", orderRequest);
        System.out.println("已成功发送信息: " + orderRequest);

        Map<String, Object> response = new HashMap<>();

        response.put("message", "ok");

        return ResponseUtils.success(response, "订单正在创建");
    }

    @KafkaListener(topics = "bookstore", groupId = "group_topic_test")
    public void topicListener(OrderRequest orderRequest) {
        logger.info("Kafka消息消费开始 - UserId: {}, ItemsCount: {}", 
                   orderRequest.getUser(), orderRequest.getItems() != null ? orderRequest.getItems().size() : 0);
        
        try {
            OrderDto createdOrder = orderService.createOrder(orderRequest);
            logger.info("订单创建成功 - OrderId: {}, OrderNumber: {}, UserId: {}, TotalAmount: {}", 
                       createdOrder.getId(), createdOrder.getOrderNumber(), orderRequest.getUser(), createdOrder.getTotalAmount());

            try {
                String payload = objectMapper.writeValueAsString(createdOrder);
                // 定向发送给下单用户
                if (orderRequest.getUser() != null && !orderRequest.getUser().isEmpty()) {
                    logger.info("开始向用户发送WebSocket消息 - UserId: {}, OrderId: {}", 
                               orderRequest.getUser(), createdOrder.getId());
                    simpleOrderWebSocketHandler.sendToUser(orderRequest.getUser(), payload);
                } else {
                    logger.warn("订单创建成功但用户标识为空，无法发送WebSocket通知 - OrderId: {}", createdOrder.getId());
                }
            } catch (JsonProcessingException e) {
                logger.error("订单序列化失败，无法发送WebSocket消息 - OrderId: {}, Error: {}", 
                           createdOrder.getId(), e.getMessage());
            }

        } catch (Exception e) {
            logger.error("订单创建失败 - UserId: {}, Error: {}", orderRequest.getUser(), e.getMessage(), e);
        }
    }

    /**
     * 获取当前用户的订单列表
     * @param status 订单状态过滤
     * @param page 页码，默认1
     * @param pageSize 每页数量，默认10
     * @param query 查询关键字
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 订单列表响应
     */
    @GetMapping
    public ApiResponse<Map<String, Object>> getOrders(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(name = "page_size", defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String query,
            @RequestParam(name = "start_date", required = false) @org.springframework.format.annotation.DateTimeFormat(pattern = "yyyy-MM-dd") java.time.LocalDate startDate,
            @RequestParam(name = "end_date", required = false) @org.springframework.format.annotation.DateTimeFormat(pattern = "yyyy-MM-dd") java.time.LocalDate endDate
    ) {
        java.time.LocalDateTime startDateTime = startDate == null ? null : startDate.atStartOfDay();
        java.time.LocalDateTime endDateTime = endDate == null ? null : endDate.atTime(java.time.LocalTime.MAX);

        Page<OrderDto> ordersPage = orderService.getCurrentUserOrdersWithFilter(status, query, startDateTime, endDateTime, page, pageSize);

        Map<String, Object> response = new HashMap<>();
        response.put("total", ordersPage.getTotalElements());
        response.put("page", page);
        response.put("page_size", pageSize);
        response.put("orders", ordersPage.getContent());

        return ResponseUtils.success(response, "获取成功");
    }

    /**
     * 获取订单详情
     * @param id 订单ID
     * @return 订单详情响应
     */
    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> getOrderById(@PathVariable Integer id) {
        try {
            Optional<OrderDto> orderOpt = orderService.getOrderById(id);
            
            if (orderOpt.isEmpty()) {
                return ResponseUtils.error(404, "订单不存在");
            }
            
            OrderDto order = orderOpt.get();
            
            // 构建返回数据
            Map<String, Object> response = new HashMap<>();
            response.put("id", order.getId());
            response.put("order_number", order.getOrderNumber());
            response.put("status", order.getStatus());
            response.put("total_amount", order.getTotalAmount());
            response.put("created_at", order.getCreatedAt());
            
            // 收货信息
            Map<String, String> shippingInfo = new HashMap<>();
            shippingInfo.put("contact_name", order.getContactName());
            shippingInfo.put("contact_phone", order.getContactPhone());
            shippingInfo.put("shipping_address", order.getShippingAddress());
            response.put("shipping_info", shippingInfo);
            
            // 订单项
            response.put("items", order.getItems());
            
            return ResponseUtils.success(response, "获取成功");
        } catch (AccessDeniedException e) {
            return ResponseUtils.error(403, e.getMessage());
        } catch (Exception e) {
            return ResponseUtils.error(e.getMessage());
        }
    }

    /**
     * 获取订单的所有订单项
     * @param orderId 订单ID
     * @return 订单项列表响应
     */
    @GetMapping("/{orderId}/items")
    public ApiResponse<List<OrderItemDto>> getOrderItems(@PathVariable Integer orderId) {
        try {
            List<OrderItemDto> orderItems = orderService.getOrderItems(orderId);
            return ResponseUtils.success(orderItems, "获取成功");
        } catch (AccessDeniedException e) {
            return ResponseUtils.error(403, e.getMessage());
        } catch (Exception e) {
            return ResponseUtils.error(e.getMessage());
        }
    }
    
    /**
     * 取消订单
     * @param id 订单ID
     * @return 取消结果响应
     */
    @PostMapping("/{id}/cancel")
    public ApiResponse<OrderDto> cancelOrder(@PathVariable Integer id) {
        try {
            OrderDto canceledOrder = orderService.cancelOrder(id);
            return ResponseUtils.success(canceledOrder, "订单已取消");
        } catch (AccessDeniedException e) {
            return ResponseUtils.error(403, e.getMessage());
        } catch (Exception e) {
            return ResponseUtils.error(e.getMessage());
        }
    }
} 