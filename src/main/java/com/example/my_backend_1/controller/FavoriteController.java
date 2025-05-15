package com.example.my_backend_1.controller;

import com.example.my_backend_1.dto.FavoriteDto;
import com.example.my_backend_1.service.FavoriteService;
import com.example.my_backend_1.utils.ResponseUtils;
import com.example.my_backend_1.utils.ResponseUtils.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    @Autowired
    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    /**
     * 获取当前用户的收藏列表
     * @param page 页码，默认1
     * @param pageSize 每页数量，默认12
     * @return 收藏列表响应
     */
    @GetMapping
    public ApiResponse<Map<String, Object>> getFavorites(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(name = "page_size", defaultValue = "12") int pageSize) {
        
        Page<FavoriteDto> favoritesPage = favoriteService.getCurrentUserFavorites(page, pageSize);
        
        Map<String, Object> response = new HashMap<>();
        response.put("total", favoritesPage.getTotalElements());
        response.put("page", page);
        response.put("page_size", pageSize);
        response.put("favorites", favoritesPage.getContent());
        
        return ResponseUtils.success(response, "获取成功");
    }

    /**
     * 添加书籍到收藏
     * @param request 包含书籍ID的请求体
     * @return 添加结果响应
     */
    @PostMapping
    public ApiResponse<FavoriteDto> addToFavorites(@RequestBody AddToFavoritesRequest request) {
        if (request.getBookId() == null) {
            return ResponseUtils.error("书籍ID不能为空");
        }
        
        try {
            FavoriteDto favorite = favoriteService.addToFavorites(request.getBookId());
            return ResponseUtils.success(favorite, "已成功收藏");
        } catch (Exception e) {
            return ResponseUtils.error(e.getMessage());
        }
    }

    /**
     * 取消收藏
     * @param bookId 书籍ID
     * @return 取消结果响应
     */
    @DeleteMapping("/{bookId}")
    public ApiResponse<Object> removeFromFavorites(@PathVariable Integer bookId) {
        try {
            favoriteService.removeFromFavorites(bookId);
            return ResponseUtils.success("已取消收藏");
        } catch (Exception e) {
            return ResponseUtils.error(e.getMessage());
        }
    }

    /**
     * 检查书籍是否已收藏
     * @param bookId 书籍ID
     * @return 检查结果响应
     */
    @GetMapping("/check/{bookId}")
    public ApiResponse<Map<String, Boolean>> checkFavorite(@PathVariable Integer bookId) {
        boolean isFavorite = favoriteService.isBookFavorited(bookId);
        
        Map<String, Boolean> response = new HashMap<>();
        response.put("is_favorite", isFavorite);
        
        return ResponseUtils.success(response, "查询成功");
    }
    
    /**
     * 添加到收藏的请求体
     */
    static class AddToFavoritesRequest {
        private Integer bookId;
        
        public Integer getBookId() {
            return bookId;
        }
        
        public void setBookId(Integer bookId) {
            this.bookId = bookId;
        }
    }
} 