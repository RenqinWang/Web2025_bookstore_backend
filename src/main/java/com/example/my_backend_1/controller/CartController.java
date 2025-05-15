package com.example.my_backend_1.controller;

import com.example.my_backend_1.dto.CartDto;
import com.example.my_backend_1.dto.CartItemDto;
import com.example.my_backend_1.service.CartService;
import com.example.my_backend_1.utils.ResponseUtils;
import com.example.my_backend_1.utils.ResponseUtils.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    @Autowired
    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /**
     * 获取当前用户的购物车
     * @return 购物车信息响应
     */
    @GetMapping
    public ApiResponse<CartDto> getCart() {
        CartDto cart = cartService.getCurrentUserCart();
        return ResponseUtils.success(cart, "获取成功");
    }

    /**
     * 添加商品到购物车
     * @param request 包含书籍ID和数量的请求体
     * @return 添加结果响应
     */
    @PostMapping("/items")
    public ApiResponse<Map<String, Object>> addToCart(@RequestBody AddToCartRequest request) {
        if (request.getBookId() == null) {
            return ResponseUtils.error("书籍ID不能为空");
        }
        
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            return ResponseUtils.error("商品数量必须大于0");
        }
        
        CartItemDto cartItem = cartService.addItemToCart(request.getBookId(), request.getQuantity());
        CartDto cart = cartService.getCurrentUserCart();
        
        Map<String, Object> response = new HashMap<>();
        response.put("cart_item", cartItem);
        response.put("cart_total", getCartTotal(cart));
        
        return ResponseUtils.success(response, "添加成功");
    }

    /**
     * 更新购物车项数量
     * @param id 购物车项ID
     * @param request 包含数量的请求体
     * @return 更新结果响应
     */
    @PatchMapping("/items/{id}")
    public ApiResponse<Map<String, Object>> updateCartItem(
            @PathVariable Integer id, 
            @RequestBody UpdateCartItemRequest request) {
        
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            return ResponseUtils.error("商品数量必须大于0");
        }
        
        Optional<CartItemDto> cartItemOpt = cartService.findCartItemById(id);
        if (cartItemOpt.isEmpty()) {
            return ResponseUtils.error(404, "购物车项不存在");
        }
        
        CartItemDto cartItem = cartService.updateCartItemQuantity(id, request.getQuantity());
        CartDto cart = cartService.getCurrentUserCart();
        
        Map<String, Object> response = new HashMap<>();
        response.put("cart_item", cartItem);
        response.put("cart_total", getCartTotal(cart));
        
        return ResponseUtils.success(response, "更新成功");
    }

    /**
     * 删除购物车项
     * @param id 购物车项ID
     * @return 删除结果响应
     */
    @DeleteMapping("/items/{id}")
    public ApiResponse<Map<String, Object>> removeCartItem(@PathVariable Integer id) {
        Optional<CartItemDto> cartItemOpt = cartService.findCartItemById(id);
        if (cartItemOpt.isEmpty()) {
            return ResponseUtils.error(404, "购物车项不存在");
        }
        
        cartService.removeCartItem(id);
        CartDto cart = cartService.getCurrentUserCart();
        
        Map<String, Object> response = new HashMap<>();
        response.put("cart_total", getCartTotal(cart));
        
        return ResponseUtils.success(response, "删除成功");
    }

    /**
     * 清空购物车
     * @return 清空结果响应
     */
    @PostMapping("/clear")
    public ApiResponse<Object> clearCart() {
        cartService.clearCart();
        return ResponseUtils.success("购物车已清空");
    }
    
    /**
     * 从购物车对象中提取总计信息
     */
    private Map<String, Object> getCartTotal(CartDto cart) {
        Map<String, Object> cartTotal = new HashMap<>();
        cartTotal.put("total_quantity", cart.getTotalQuantity());
        cartTotal.put("total_amount", cart.getTotalAmount());
        return cartTotal;
    }
    
    /**
     * 添加到购物车的请求体
     */
    static class AddToCartRequest {
        private Integer bookId;
        private Integer quantity;
        
        public Integer getBookId() {
            return bookId;
        }
        
        public void setBookId(Integer bookId) {
            this.bookId = bookId;
        }
        
        public Integer getQuantity() {
            return quantity;
        }
        
        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }
    
    /**
     * 更新购物车项的请求体
     */
    static class UpdateCartItemRequest {
        private Integer quantity;
        
        public Integer getQuantity() {
            return quantity;
        }
        
        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }
} 