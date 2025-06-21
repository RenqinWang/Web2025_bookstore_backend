package com.example.my_backend_1.service.impl;

import com.example.my_backend_1.dao.UserDao;
import com.example.my_backend_1.entity.Book;
import com.example.my_backend_1.entity.Order;
import com.example.my_backend_1.entity.OrderItem;
import com.example.my_backend_1.entity.User;
import com.example.my_backend_1.repository.BookRepository;
import com.example.my_backend_1.repository.OrderItemRepository;
import com.example.my_backend_1.repository.OrderRepository;
import com.example.my_backend_1.repository.UserRepository;
import com.example.my_backend_1.service.StatisticsService;
import com.example.my_backend_1.dto.UserPurchaseStatsDTO;
import com.example.my_backend_1.dto.UserPurchaseBookDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsServiceImpl implements StatisticsService {
    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final UserDao userDao;

    @Autowired
    public StatisticsServiceImpl(OrderItemRepository orderItemRepository,
                                 OrderRepository orderRepository,
                                 BookRepository bookRepository,
                                 UserRepository userRepository,
                                 UserDao userDao) {
        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.userDao = userDao;
    }

    @Override
    public List<Map<String, Object>> getBestSellers(LocalDateTime startDate, LocalDateTime endDate, int limit) {
        // 1. 查找指定时间范围内的所有订单（排除已取消的订单）
        List<Order> orders = orderRepository.findAll().stream()
                .filter(o -> !o.getCreatedAt().isBefore(startDate) && !o.getCreatedAt().isAfter(endDate))
                .filter(o -> !"已取消".equals(o.getStatus())) // 排除已取消的订单
                .toList();
        if (orders.isEmpty()) {
            return Collections.emptyList();
        }
        // 2. 查找所有订单项
        List<Integer> orderIds = orders.stream().map(Order::getId).toList();
        List<OrderItem> orderItems = orderItemRepository.findAll().stream()
                .filter(oi -> orderIds.contains(oi.getOrder().getId()))
                .toList();
        // 3. 统计每本书的销量
        Map<Integer, Long> bookSales = new HashMap<>();
        for (OrderItem item : orderItems) {
            Integer bookId = item.getBook().getId();
            Long quantity = bookSales.getOrDefault(bookId, 0L);
            bookSales.put(bookId, quantity + item.getQuantity());
        }
        // 4. 排序并组装返回
        List<Map.Entry<Integer, Long>> sorted = bookSales.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(limit)
                .toList();
        List<Map<String, Object>> list = new ArrayList<>();
        for (Map.Entry<Integer, Long> entry : sorted) {
            Integer bookId = entry.getKey();
            Long soldQuantity = entry.getValue();
            Optional<Book> bookOpt = bookRepository.findById(bookId);
            if (bookOpt.isPresent()) {
                Book book = bookOpt.get();
                Map<String, Object> map = new HashMap<>();
                Map<String, Object> bookMap = new HashMap<>();
                bookMap.put("id", book.getId());
                bookMap.put("title", book.getTitle());
                bookMap.put("author", book.getAuthor());
                bookMap.put("cover", book.getCoverUrl());
                bookMap.put("isbn", book.getIsbn());
                map.put("book", bookMap);
                map.put("sold_quantity", soldQuantity);
                list.add(map);
            }
        }
        return list;
    }

    @Override
    public List<Map<String, Object>> getTopUsers(LocalDateTime startDate, LocalDateTime endDate, int limit) {
        // 1. 查找指定时间范围内的所有订单（排除已取消的订单）
        List<Order> orders = orderRepository.findAll().stream()
                .filter(o -> !o.getCreatedAt().isBefore(startDate) && !o.getCreatedAt().isAfter(endDate))
                .filter(o -> !"已取消".equals(o.getStatus())) // 排除已取消的订单
                .toList();
        if (orders.isEmpty()) {
            return Collections.emptyList();
        }
        // 2. 查找所有订单项
        List<Integer> orderIds = orders.stream().map(Order::getId).toList();
        List<OrderItem> orderItems = orderItemRepository.findAll().stream()
                .filter(oi -> orderIds.contains(oi.getOrder().getId()))
                .toList();
        // 3. 统计每个人购买金额
        Map<Integer, BigDecimal> bookSalesTotal = new HashMap<>();
        for (OrderItem item : orderItems) {
            Integer userId = item.getOrder().getUser().getId();
            BigDecimal subtotal = item.getBook().getPrice().multiply(new BigDecimal(item.getQuantity()));
            BigDecimal total = bookSalesTotal.getOrDefault(userId, BigDecimal.ZERO);
            bookSalesTotal.put(userId, subtotal.add(total));
        }
        // 4. 排序并组装返回
        List<Map.Entry<Integer, BigDecimal>> sorted = bookSalesTotal.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(limit)
                .toList();

        List<Map<String, Object>> list = new ArrayList<>();
        for (Map.Entry<Integer, BigDecimal> entry : sorted) {
            Integer userId = entry.getKey();
            BigDecimal totalAmount = entry.getValue();
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                Map<String, Object> map = new HashMap<>();
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("id", user.getId());
                userMap.put("username", user.getUsername());
                userMap.put("name", user.getName());
                map.put("user", userMap);
                map.put("total_amount", totalAmount);
                list.add(map);
            }
        }
        return list;
    }

    @Override
    public UserPurchaseStatsDTO getUserPurchaseStats(LocalDateTime startDate, LocalDateTime endDate) {
        // 1. 获取当前登录用户
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userDao.findByUsername(username).orElse(null);
        if (currentUser == null) {
            return null;
        }
        // 2. 查找指定时间范围内的所有订单（排除已取消的订单）
        List<Order> orders = orderRepository.findAll().stream()
                .filter(o -> !o.getCreatedAt().isBefore(startDate) && !o.getCreatedAt().isAfter(endDate))
                .filter(o -> o.getUser().getId().equals(currentUser.getId()))
                .filter(o -> !"已取消".equals(o.getStatus())) // 排除已取消的订单
                .toList();
        if (orders.isEmpty()) {
            return buildEmptyUserPurchaseStats();
        }
        // 3. 查找所有订单项
        List<Integer> orderIds = orders.stream().map(Order::getId).toList();
        List<OrderItem> orderItems = orderItemRepository.findAll().stream()
                .filter(oi -> orderIds.contains(oi.getOrder().getId()))
                .toList();
        // 4. 统计用户购买情况
        Map<Integer, Integer> bookQuantities = new HashMap<>();
        int totalBooks = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItem item : orderItems) {
            Integer bookId = item.getBook().getId();
            Integer quantity = item.getQuantity();
            BigDecimal price = item.getPrice();
            // 统计每本书的购买数量
            Integer currentQuantity = bookQuantities.getOrDefault(bookId, 0);
            bookQuantities.put(bookId, currentQuantity + quantity);
            // 累计总购买数量和总金额
            totalBooks += quantity;
            totalAmount = totalAmount.add(price.multiply(new BigDecimal(quantity)));
        }
        // 5. 组装返回结果
        List<UserPurchaseBookDTO> books = new ArrayList<>();
        // 按购买数量降序排序
        List<Map.Entry<Integer, Integer>> sortedBooks = bookQuantities.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .toList();
        for (Map.Entry<Integer, Integer> entry : sortedBooks) {
            Integer bookId = entry.getKey();
            Integer quantity = entry.getValue();
            Optional<Book> bookOpt = bookRepository.findById(bookId);
            if (bookOpt.isPresent()) {
                Book book = bookOpt.get();
                UserPurchaseBookDTO bookDTO = new UserPurchaseBookDTO();
                bookDTO.setBookId(book.getId());
                bookDTO.setTitle(book.getTitle());
                bookDTO.setIsbn(book.getIsbn());
                bookDTO.setQuantity(quantity);
                books.add(bookDTO);
            }
        }
        UserPurchaseStatsDTO result = new UserPurchaseStatsDTO();
        result.setTotalBooks(totalBooks);
        result.setTotalAmount(totalAmount);
        result.setBooks(books);
        return result;
    }

    /**
     * 构建空的用户购买统计结果
     */
    private UserPurchaseStatsDTO buildEmptyUserPurchaseStats() {
        UserPurchaseStatsDTO result = new UserPurchaseStatsDTO();
        result.setTotalBooks(0);
        result.setTotalAmount(BigDecimal.ZERO);
        result.setBooks(new ArrayList<>());
        return result;
    }
} 