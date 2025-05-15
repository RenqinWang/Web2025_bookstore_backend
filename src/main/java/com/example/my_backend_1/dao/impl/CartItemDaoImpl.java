package com.example.my_backend_1.dao.impl;

import com.example.my_backend_1.dao.CartItemDao;
import com.example.my_backend_1.entity.Book;
import com.example.my_backend_1.entity.CartItem;
import com.example.my_backend_1.entity.User;
import com.example.my_backend_1.repository.CartItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public class CartItemDaoImpl implements CartItemDao {

    private final CartItemRepository cartItemRepository;
    
    @Autowired
    public CartItemDaoImpl(CartItemRepository cartItemRepository) {
        this.cartItemRepository = cartItemRepository;
    }
    
    @Override
    public CartItem save(CartItem cartItem) {
        return cartItemRepository.save(cartItem);
    }
    
    @Override
    public Optional<CartItem> findById(Integer id) {
        return cartItemRepository.findById(id);
    }
    
    @Override
    public void deleteById(Integer id) {
        cartItemRepository.deleteById(id);
    }
    
    @Override
    public List<CartItem> findByUser(User user) {
        return cartItemRepository.findByUser(user);
    }
    
    @Override
    public Optional<CartItem> findByUserAndBook(User user, Book book) {
        return cartItemRepository.findByUserAndBook(user, book);
    }
    
    @Override
    public boolean existsByUserAndBook(User user, Book book) {
        return cartItemRepository.existsByUserAndBook(user, book);
    }
    
    @Override
    public Integer countItemsQuantityByUser(User user) {
        Integer count = cartItemRepository.countItemsQuantityByUser(user);
        return count != null ? count : 0;
    }
    
    @Override
    public BigDecimal calculateTotalAmountByUser(User user) {
        BigDecimal total = cartItemRepository.calculateTotalAmountByUser(user);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    @Override
    public void deleteByUser(User user) {
        cartItemRepository.deleteByUser(user);
    }
} 