package com.example.my_backend_1.service.impl;

import com.example.my_backend_1.dao.*;
import com.example.my_backend_1.dto.*;
import com.example.my_backend_1.entity.*;
import com.example.my_backend_1.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    private final OrderDao orderDao;
    private final OrderItemDao orderItemDao;
    private final BookDao bookDao;
    private final CartItemDao cartItemDao;
    private final UserDao userDao;

    @Autowired
    public OrderServiceImpl(OrderDao orderDao, OrderItemDao orderItemDao,
                            BookDao bookDao, CartItemDao cartItemDao, UserDao userDao) {
        this.orderDao = orderDao;
        this.orderItemDao = orderItemDao;
        this.bookDao = bookDao;
        this.cartItemDao = cartItemDao;
        this.userDao = userDao;
    }

    @Override
    @Transactional
    public OrderDto createOrder(OrderRequest orderRequest) {
        Optional<User> user = userDao.findByUsername(orderRequest.getUser().trim());
        User currentUser = null;
        if (user.isPresent()) {
            currentUser = user.get();
        }



        // 验证订单信息
        if (orderRequest.getItems() == null || orderRequest.getItems().isEmpty()) {
            throw new RuntimeException("订单项不能为空");
        }

        if (orderRequest.getShippingAddress() == null || orderRequest.getShippingAddress().trim().isEmpty()) {
            throw new RuntimeException("送货地址不能为空");
        }

        if (orderRequest.getContactName() == null || orderRequest.getContactName().trim().isEmpty()) {
            throw new RuntimeException("联系人姓名不能为空");
        }

        if (orderRequest.getContactPhone() == null || orderRequest.getContactPhone().trim().isEmpty()) {
            throw new RuntimeException("联系电话不能为空");
        }

        // 创建订单
        Order order = new Order();
        order.setUser(currentUser);
        // TODO 是否需要订单号？
        //order.setOrderNumber(generateOrderNumber());
        order.setStatus("待支付");
        order.setCreatedAt(LocalDateTime.now());
        order.setShippingAddress(orderRequest.getShippingAddress());
        order.setContactName(orderRequest.getContactName());
        order.setContactPhone(orderRequest.getContactPhone());

        // 计算总金额并创建订单项
        List<OrderItem> orderItems = new ArrayList<>();
        for (OrderRequest.OrderItemRequest itemRequest : orderRequest.getItems()) {
            Book book = bookDao.findById(itemRequest.getBookId())
                    .orElseThrow(() -> new RuntimeException("图书不存在：" + itemRequest.getBookId()));
            
            // 检查书籍是否已被删除
            if (book.getStatus() == Book.BookStatus.DISABLED) {
                throw new RuntimeException("图书《" + book.getTitle() + "》已下架，无法订购");
            }
            
            if (itemRequest.getQuantity() <= 0) {
                throw new RuntimeException("商品数量必须大于0");
            }
            
            // 检查库存是否充足
            if (book.getStock() < itemRequest.getQuantity()) {
                throw new RuntimeException("图书《" + book.getTitle() + "》库存不足，当前库存：" + book.getStock() + "，需要：" + itemRequest.getQuantity());
            }
            
            // 更新库存
            book.setStock(book.getStock() - itemRequest.getQuantity());
            bookDao.save(book);
            
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setBook(book);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setPrice(book.getPrice());
            orderItems.add(orderItem);
        }
        // 保存订单和订单项
        try {
//            int err = 1/0;
            Order savedOrder = orderDao.save(order);
            for (OrderItem orderItem : orderItems) {
                orderItem.setOrder(savedOrder);
                orderItemDao.save(orderItem);
            }

//            int err = 1 / 0;

            log.info("正常完成订单的创建");

            // 清空购物车（如果是从购物车下单的，可选）
            // cartItemDao.deleteByUser(currentUser);

            return convertToDto(savedOrder, orderItems);
        } catch (RuntimeException e) {
            log.error("事务发生回滚：" + e.getMessage());
            throw e;
        }
    }

    @Override
    public Page<OrderDto> getCurrentUserOrders(Integer page, Integer size) {
        User currentUser = getCurrentUser();
        PageRequest pageRequest = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        Page<Order> ordersPage = orderDao.findByUser(currentUser, pageRequest);

        return ordersPage.map(order -> {
            List<OrderItem> orderItems = orderItemDao.findByOrder(order);
            return convertToDto(order, orderItems);
        });
    }

    @Override
    public Page<OrderDto> getCurrentUserOrdersByStatus(String status, Integer page, Integer size) {
        User currentUser = getCurrentUser();
        PageRequest pageRequest = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        Page<Order> ordersPage = orderDao.findByUserAndStatus(currentUser, status, pageRequest);

        return ordersPage.map(order -> {
            List<OrderItem> orderItems = orderItemDao.findByOrder(order);
            return convertToDto(order, orderItems);
        });
    }

    @Override
    public Optional<OrderDto> getOrderById(Integer orderId) {
        User currentUser = getCurrentUser();
        Optional<Order> orderOpt = orderDao.findById(orderId);

        if (orderOpt.isEmpty()) {
            return Optional.empty();
        }

        Order order = orderOpt.get();

        // 确保只能查看自己的订单
        if (!currentUser.getRole().equals("admin") && !order.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("无权限查看此订单");
        }

        List<OrderItem> orderItems = orderItemDao.findByOrder(order);
        return Optional.of(convertToDto(order, orderItems));
    }

    @Override
    public List<OrderItemDto> getOrderItems(Integer orderId) {
        User currentUser = getCurrentUser();
        Optional<Order> orderOpt = orderDao.findById(orderId);

        if (orderOpt.isEmpty()) {
            throw new RuntimeException("订单不存在");
        }

        Order order = orderOpt.get();

        // 确保只能查看自己的订单
        if (!order.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("无权限查看此订单");
        }

        List<OrderItem> orderItems = orderItemDao.findByOrder(order);
        return orderItems.stream()
                .map(this::convertOrderItemToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderDto cancelOrder(Integer orderId) {
        User currentUser = getCurrentUser();
        Order order = orderDao.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        // 确保只能操作自己的订单
        if (!order.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("无权限操作此订单");
        }

        // 检查订单状态是否为"待支付"
        if (!"待支付".equals(order.getStatus())) {
            throw new RuntimeException("只有待支付状态的订单才能取消");
        }

        // 获取订单项并恢复库存
        List<OrderItem> orderItems = orderItemDao.findByOrder(order);
        for (OrderItem orderItem : orderItems) {
            Book book = orderItem.getBook();
            book.setStock(book.getStock() + orderItem.getQuantity());
            bookDao.save(book);
        }

        // 更新订单状态为"已取消"
        order.setStatus("已取消");
        order = orderDao.save(order);

        return convertToDto(order, orderItems);
    }

    @Override
    public Page<OrderDto> getAllOrders(String status, String bookTitle, LocalDateTime startDate, LocalDateTime endDate, String query, Integer page, Integer pageSize) {
        // 1. 获取所有订单
        List<Order> allOrders = orderDao.findAll();

        // 2. 根据过滤条件筛选订单
        List<Order> filteredOrders = allOrders.stream()
                .filter(order -> status == null || status.isEmpty() || order.getStatus().equals(status))
                .filter(order -> startDate == null || !order.getCreatedAt().isBefore(startDate))
                .filter(order -> endDate == null || !order.getCreatedAt().isAfter(endDate))
//                .filter(order -> query == null || query.isEmpty())
                .filter(order -> bookTitle == null || bookTitle.isEmpty() ||
                        orderItemDao.findByOrder(order).stream()
                                .anyMatch(item -> item.getBook().getTitle().toLowerCase().contains(bookTitle.toLowerCase())))
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt())) // 按创建时间降序排序
                .toList();

        // 3. 手动分页
        int totalElements = filteredOrders.size();
        int totalPages = (int) Math.ceil((double) totalElements / pageSize);
        int startIndex = (page - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalElements);

        List<Order> pageOrders = startIndex < totalElements ?
                filteredOrders.subList(startIndex, endIndex) :
                new ArrayList<>();

        // 4. 转换为DTO并组装分页结果
        List<OrderDto> orderDtos = pageOrders.stream()
                .map(order -> {
                    List<OrderItem> orderItems = orderItemDao.findByOrder(order);
                    return convertToDto(order, orderItems);
                })
                .toList();
    // 返回分页结果
    return new org.springframework.data.domain.PageImpl<>(orderDtos, 
            org.springframework.data.domain.PageRequest.of(page - 1, pageSize), 
            totalElements);
    }

    @Override
    public Page<OrderDto> getCurrentUserOrdersWithFilter(String status, String query, LocalDateTime startDate, LocalDateTime endDate, Integer page, Integer pageSize) {
        User currentUser = getCurrentUser();
        List<Order> allOrders = orderDao.findByUser(currentUser, Pageable.unpaged()).getContent();

        // 过滤
        List<Order> filteredOrders = allOrders.stream()
                .filter(order -> status == null || status.isEmpty() || order.getStatus().equals(status))
                .filter(order -> startDate == null || !order.getCreatedAt().isBefore(startDate))
                .filter(order -> endDate == null || !order.getCreatedAt().isAfter(endDate))
                .filter(order -> query == null || query.isEmpty() ||
//                        (order.getOrderNumber() != null && order.getOrderNumber().toLowerCase().contains(query.toLowerCase())) ||
                        (order.getContactName() != null && order.getContactName().toLowerCase().contains(query.toLowerCase())) ||
                        (order.getContactPhone() != null && order.getContactPhone().contains(query)) ||
                        orderItemDao.findByOrder(order).stream().anyMatch(item -> item.getBook().getTitle().toLowerCase().contains(query.toLowerCase()))
                )
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .toList();

        // 分页
        int totalElements = filteredOrders.size();
        int startIndex = (page - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalElements);
        List<Order> pageOrders = startIndex < totalElements ? filteredOrders.subList(startIndex, endIndex) : new ArrayList<>();

        List<OrderDto> orderDtos = pageOrders.stream()
                .map(order -> {
                    List<OrderItem> orderItems = orderItemDao.findByOrder(order);
                    return convertToDto(order, orderItems);
                })
                .toList();

        return new PageImpl<>(orderDtos, PageRequest.of(page - 1, pageSize), totalElements);
    }

    // 辅助方法：生成订单号
    private String generateOrderNumber() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    // 辅助方法：获取当前登录用户
    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userDao.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户未登录"));
    }

    // 辅助方法：将Order实体转换为OrderDto
    private OrderDto convertToDto(Order order, List<OrderItem> orderItems) {
        OrderDto orderDto = new OrderDto();
        BeanUtils.copyProperties(order, orderDto);
        List<OrderItemDto> orderItemDtos = orderItems.stream()
                .map(this::convertOrderItemToDto)
                .collect(Collectors.toList());
        orderDto.setItems(orderItemDtos);
        orderDto.setItemsCount(orderItems.stream().mapToInt(OrderItem::getQuantity).sum());
        // 动态设置总金额
        orderDto.setTotalAmount(order.getTotalAmount());
        return orderDto;
    }

    // 辅助方法：将OrderItem实体转换为OrderItemDto
    private OrderItemDto convertOrderItemToDto(OrderItem orderItem) {
        // 不再对price做除法，直接保留下单时单价
        OrderItemDto orderItemDto = new OrderItemDto();
        BeanUtils.copyProperties(orderItem, orderItemDto);
        // 设置书籍信息
        if (orderItem.getBook() != null) {
            BookDto bookDto = new BookDto();
            BeanUtils.copyProperties(orderItem.getBook(), bookDto);
            // 设置图书分类
            if (orderItem.getBook().getCategory() != null) {
                CategoryDto categoryDto = new CategoryDto();
                BeanUtils.copyProperties(orderItem.getBook().getCategory(), categoryDto);
                bookDto.setCategory(categoryDto);
            }
            orderItemDto.setBook(bookDto);
        }
        // 设置小计金额
        orderItemDto.setSubtotal(orderItem.getPrice().multiply(new java.math.BigDecimal(orderItem.getQuantity())));
        return orderItemDto;
    }
}

