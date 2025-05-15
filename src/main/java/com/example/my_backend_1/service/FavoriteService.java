package com.example.my_backend_1.service;

import com.example.my_backend_1.dto.FavoriteDto;
import org.springframework.data.domain.Page;

public interface FavoriteService {
    // 获取当前用户的收藏列表
    Page<FavoriteDto> getCurrentUserFavorites(int page, int size);
    
    // 添加书籍到收藏
    FavoriteDto addToFavorites(Integer bookId);
    
    // 从收藏中移除书籍
    void removeFromFavorites(Integer bookId);
    
    // 检查书籍是否已被当前用户收藏
    boolean isBookFavorited(Integer bookId);
} 