package com.example.my_backend_1.dao.impl;

import com.example.my_backend_1.dao.OrderItemDao;
import com.example.my_backend_1.entity.Order;
import com.example.my_backend_1.entity.OrderItem;
import com.example.my_backend_1.repository.OrderItemRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Repository
public class OrderItemDaoImpl implements OrderItemDao {

    private final OrderItemRepository orderItemRepository;
    
    @Autowired
    public OrderItemDaoImpl(OrderItemRepository orderItemRepository) {
        this.orderItemRepository = orderItemRepository;
    }
    
    @Override
//    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Transactional(propagation = Propagation.REQUIRED)
    public OrderItem save(OrderItem orderItem) {
//        int err = 1 / 0;
        log.info("正常完成插入订单项");
        return orderItemRepository.save(orderItem);
    }
    
    @Override
    public Optional<OrderItem> findById(Integer id) {
        return orderItemRepository.findById(id);
    }
    
    @Override
    public void deleteById(Integer id) {
        orderItemRepository.deleteById(id);
    }
    
    @Override
    public List<OrderItem> findByOrder(Order order) {
        return orderItemRepository.findByOrder(order);
    }
    
    @Override
    public Integer countItemsQuantityByOrder(Order order) {
        Integer count = orderItemRepository.countItemsQuantityByOrder(order);
        return count != null ? count : 0;
    }
} 