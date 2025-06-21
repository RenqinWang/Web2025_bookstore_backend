package com.example.my_backend_1.dao.impl;

import com.example.my_backend_1.dao.OrderDao;
import com.example.my_backend_1.entity.Order;
import com.example.my_backend_1.entity.User;
import com.example.my_backend_1.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class OrderDaoImpl implements OrderDao {

    private final OrderRepository orderRepository;
    
    @Autowired
    public OrderDaoImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }
    
    @Override
    public Order save(Order order) {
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