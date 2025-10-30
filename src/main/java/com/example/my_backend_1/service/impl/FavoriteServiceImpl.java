package com.example.my_backend_1.service.impl;

import com.example.my_backend_1.dao.BookDao;
import com.example.my_backend_1.dao.BookInventoryDao;
import com.example.my_backend_1.dao.FavoriteDao;
import com.example.my_backend_1.dao.UserDao;
import com.example.my_backend_1.dto.BookDto;
import com.example.my_backend_1.dto.CategoryDto;
import com.example.my_backend_1.dto.FavoriteDto;
import com.example.my_backend_1.entity.Book;
import com.example.my_backend_1.entity.Favorite;
import com.example.my_backend_1.entity.User;
import com.example.my_backend_1.service.FavoriteService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteDao favoriteDao;
    private final BookDao bookDao;
    private final UserDao userDao;
    private final BookInventoryDao bookInventoryDao;

    @Autowired
    public FavoriteServiceImpl(FavoriteDao favoriteDao, BookDao bookDao, UserDao userDao,
                               BookInventoryDao bookInventoryDao) {
        this.favoriteDao = favoriteDao;
        this.bookDao = bookDao;
        this.userDao = userDao;
        this.bookInventoryDao = bookInventoryDao;
    }

    @Override
    public Page<FavoriteDto> getCurrentUserFavorites(int page, int size) {
        User currentUser = getCurrentUser();
        PageRequest pageRequest = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        Page<Favorite> favoritesPage = favoriteDao.findByUser(currentUser, pageRequest);
        
        return favoritesPage.map(this::convertToDto);
    }

    @Override
    @Transactional
    public FavoriteDto addToFavorites(Integer bookId) {
        User currentUser = getCurrentUser();
        Book book = bookDao.findById(bookId)
                .orElseThrow(() -> new RuntimeException("图书不存在"));
        
        // 检查书籍是否已被删除
        if (book.getStatus() == Book.BookStatus.DISABLED) {
            throw new RuntimeException("该图书已下架，无法收藏");
        }
        
        // 检查是否已经收藏
        if (favoriteDao.existsByUserAndBook(currentUser, book)) {
            throw new RuntimeException("该图书已在收藏列表中");
        }
        
        // 创建新的收藏
        Favorite favorite = new Favorite();
        favorite.setUser(currentUser);
        favorite.setBook(book);
        favorite.setCreatedAt(LocalDateTime.now());
        
        favorite = favoriteDao.save(favorite);
        return convertToDto(favorite);
    }

    @Override
    @Transactional
    public void removeFromFavorites(Integer bookId) {
        User currentUser = getCurrentUser();
        Book book = bookDao.findById(bookId)
                .orElseThrow(() -> new RuntimeException("图书不存在"));
        
        // 检查是否已经收藏
        if (!favoriteDao.existsByUserAndBook(currentUser, book)) {
            throw new RuntimeException("该图书未被收藏");
        }
        
        favoriteDao.deleteByUserAndBook(currentUser, book);
    }

    @Override
    public boolean isBookFavorited(Integer bookId) {
        try {
            User currentUser = getCurrentUser();
            Optional<Book> bookOpt = bookDao.findById(bookId);
            
            if (bookOpt.isEmpty()) {
                return false;
            }
            
            return favoriteDao.existsByUserAndBook(currentUser, bookOpt.get());
        } catch (Exception e) {
            // 如果获取当前用户失败，则表示未登录，返回false
            return false;
        }
    }
    
    // 辅助方法：获取当前登录用户
    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userDao.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户未登录"));
    }
    
    // 辅助方法：将实体转换为DTO
    private FavoriteDto convertToDto(Favorite favorite) {
        FavoriteDto favoriteDto = new FavoriteDto();
        BeanUtils.copyProperties(favorite, favoriteDto);
        
        // 设置书籍信息
        if (favorite.getBook() != null) {
            BookDto bookDto = new BookDto();
            BeanUtils.copyProperties(favorite.getBook(), bookDto);
            
            // 设置图书分类
            if (favorite.getBook().getCategory() != null) {
                CategoryDto categoryDto = new CategoryDto();
                BeanUtils.copyProperties(favorite.getBook().getCategory(), categoryDto);
                bookDto.setCategory(categoryDto);
            }
            
            // 已收藏的图书肯定是收藏状态
            bookDto.setFavorite(true);
            bookDto.setStock(bookInventoryDao.getStockOrDefault(favorite.getBook().getId()));
            favoriteDto.setBook(bookDto);
        }
        
        return favoriteDto;
    }
} 