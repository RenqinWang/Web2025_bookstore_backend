package com.example.my_backend_1.service.impl;

import com.example.my_backend_1.dao.BookDao;
import com.example.my_backend_1.dao.BookInventoryDao;
import com.example.my_backend_1.dao.CartItemDao;
import com.example.my_backend_1.dao.UserDao;
import com.example.my_backend_1.dto.BookDto;
import com.example.my_backend_1.dto.CartDto;
import com.example.my_backend_1.dto.CartItemDto;
import com.example.my_backend_1.entity.Book;
import com.example.my_backend_1.entity.CartItem;
import com.example.my_backend_1.entity.User;
import com.example.my_backend_1.service.CartService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartService {

    private final CartItemDao cartItemDao;
    private final BookDao bookDao;
    private final UserDao userDao;
    private final BookInventoryDao bookInventoryDao;

    @Autowired
    public CartServiceImpl(CartItemDao cartItemDao, BookDao bookDao, UserDao userDao,
                           BookInventoryDao bookInventoryDao) {
        this.cartItemDao = cartItemDao;
        this.bookDao = bookDao;
        this.userDao = userDao;
        this.bookInventoryDao = bookInventoryDao;
    }

    @Override
    public CartDto getCurrentUserCart() {
        User currentUser = getCurrentUser();
        
        List<CartItem> cartItems = cartItemDao.findByUser(currentUser);
        List<CartItemDto> cartItemDtos = cartItems.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        
        Integer totalQuantity = cartItemDao.countItemsQuantityByUser(currentUser);
        BigDecimal totalAmount = cartItemDao.calculateTotalAmountByUser(currentUser);
        
        CartDto cartDto = new CartDto();
        cartDto.setItems(cartItemDtos);
        cartDto.setTotalQuantity(totalQuantity);
        cartDto.setTotalAmount(totalAmount);
        
        return cartDto;
    }

    @Override
    @Transactional
    public CartItemDto addItemToCart(Integer bookId, Integer quantity) {
        User currentUser = getCurrentUser();
        Book book = bookDao.findById(bookId)
                .orElseThrow(() -> new RuntimeException("图书不存在"));
        
        // 检查书籍是否已被删除
        if (book.getStatus() == Book.BookStatus.DISABLED) {
            throw new RuntimeException("该图书已下架，无法添加到购物车");
        }
        
        if (quantity <= 0) {
            throw new RuntimeException("商品数量必须大于0");
        }
        
        // 检查该图书是否已在购物车中
        Optional<CartItem> existingCartItem = cartItemDao.findByUserAndBook(currentUser, book);
        CartItem cartItem;
        
        if (existingCartItem.isPresent()) {
            // 如果已存在，则更新数量
            cartItem = existingCartItem.get();
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
        } else {
            // 如果不存在，则创建新的购物车项
            cartItem = new CartItem();
            cartItem.setUser(currentUser);
            cartItem.setBook(book);
            cartItem.setQuantity(quantity);
        }
        
        cartItem = cartItemDao.save(cartItem);
        return convertToDto(cartItem);
    }

    @Override
    @Transactional
    public CartItemDto updateCartItemQuantity(Integer cartItemId, Integer quantity) {
        if (quantity <= 0) {
            throw new RuntimeException("商品数量必须大于0");
        }
        
        User currentUser = getCurrentUser();
        CartItem cartItem = cartItemDao.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("购物车项不存在"));
        
        // 确保只能修改自己的购物车
        if (!cartItem.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("无权限修改此购物车项");
        }
        
        cartItem.setQuantity(quantity);
        cartItem = cartItemDao.save(cartItem);
        
        return convertToDto(cartItem);
    }

    @Override
    @Transactional
    public void removeCartItem(Integer cartItemId) {
        User currentUser = getCurrentUser();
        CartItem cartItem = cartItemDao.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("购物车项不存在"));
        
        // 确保只能删除自己的购物车项
        if (!cartItem.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("无权限删除此购物车项");
        }
        
        cartItemDao.deleteById(cartItemId);
    }

    @Override
    @Transactional
    public void clearCart() {
        User currentUser = getCurrentUser();
        cartItemDao.deleteByUser(currentUser);
    }

    @Override
    public Optional<CartItemDto> findCartItemById(Integer cartItemId) {
        User currentUser = getCurrentUser();
        Optional<CartItem> cartItemOpt = cartItemDao.findById(cartItemId);
        
        if (cartItemOpt.isEmpty()) {
            return Optional.empty();
        }
        
        CartItem cartItem = cartItemOpt.get();
        // 确保只能查看自己的购物车项
        if (!cartItem.getUser().getId().equals(currentUser.getId())) {
            return Optional.empty();
        }
        
        return Optional.of(convertToDto(cartItem));
    }
    
    // 辅助方法：获取当前登录用户
    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userDao.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户未登录"));
    }
    
    // 辅助方法：将实体转换为DTO
    private CartItemDto convertToDto(CartItem cartItem) {
        CartItemDto cartItemDto = new CartItemDto();
        BeanUtils.copyProperties(cartItem, cartItemDto);
        
        // 设置书籍信息
        if (cartItem.getBook() != null) {
            BookDto bookDto = new BookDto();
            BeanUtils.copyProperties(cartItem.getBook(), bookDto);
            
            // 设置图书分类
            if (cartItem.getBook().getCategory() != null) {
                com.example.my_backend_1.dto.CategoryDto categoryDto = new com.example.my_backend_1.dto.CategoryDto();
                BeanUtils.copyProperties(cartItem.getBook().getCategory(), categoryDto);
                bookDto.setCategory(categoryDto);
            }
            
            bookDto.setStock(bookInventoryDao.getStockOrDefault(cartItem.getBook().getId()));
            cartItemDto.setBook(bookDto);
        }
        
        // 计算小计金额
        BigDecimal price = cartItem.getBook().getPrice();
        Integer quantity = cartItem.getQuantity();
        cartItemDto.setSubtotal(price.multiply(new BigDecimal(quantity)));
        
        return cartItemDto;
    }
} 