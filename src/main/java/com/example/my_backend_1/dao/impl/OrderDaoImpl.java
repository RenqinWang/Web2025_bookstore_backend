package com.example.my_backend_1.dao.impl;

import com.example.my_backend_1.dao.OrderDao;
import com.example.my_backend_1.entity.Order;
import com.example.my_backend_1.entity.User;
import com.example.my_backend_1.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Repository
public class OrderDaoImpl implements OrderDao {

    private final OrderRepository orderRepository;
    
    @Autowired
    public OrderDaoImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }
    
    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public Order save(Order order) {
        log.info("正常完成插入订单");
        return orderRepository.save(order);
    }
    
    @Override
    public Optional<Order> findById(Integer id) {
        return orderRepository.findById(id);
    }
    
    @Override
    public void deleteById(Integer id) {
        orderRepository.deleteById(id);
    }
    
    @Override
    public Page<Order> findByUser(User user, Pageable pageable) {
        return orderRepository.findByUser(user, pageable);
    }

    @Override
    public Page<Order> findByUserAndStatus(User user, String status, Pageable pageable) {
        return orderRepository.findByUserAndStatus(user, status, pageable);
    }

    @Override
    public List<Order> findAll(){
        return orderRepository.findAll();
    }
} 