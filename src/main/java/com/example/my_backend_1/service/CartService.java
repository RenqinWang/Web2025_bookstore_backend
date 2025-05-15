package com.example.my_backend_1.service;

import com.example.my_backend_1.dto.CartDto;
import com.example.my_backend_1.dto.CartItemDto;

import java.util.Optional;

public interface CartService {
    // 获取当前用户的购物车
    CartDto getCurrentUserCart();
    
    // 添加商品到购物车
    CartItemDto addItemToCart(Integer bookId, Integer quantity);
    
    // 更新购物车中商品的数量
    CartItemDto updateCartItemQuantity(Integer cartItemId, Integer quantity);
    
    // 从购物车中删除商品
    void removeCartItem(Integer cartItemId);
    
    // 清空购物车
    void clearCart();
    
    // 根据ID获取购物车项
    Optional<CartItemDto> findCartItemById(Integer cartItemId);
} 