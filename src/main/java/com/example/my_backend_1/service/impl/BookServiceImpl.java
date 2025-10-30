package com.example.my_backend_1.service.impl;

import com.example.my_backend_1.dao.BookDao;
import com.example.my_backend_1.dao.CategoryDao;
import com.example.my_backend_1.dao.FavoriteDao;
import com.example.my_backend_1.dao.BookInventoryDao;
import com.example.my_backend_1.dao.UserDao;
import com.example.my_backend_1.dto.BookDto;
import com.example.my_backend_1.entity.Book;
import com.example.my_backend_1.entity.Category;
import com.example.my_backend_1.entity.User;
import com.example.my_backend_1.service.BookService;
import com.example.my_backend_1.service.cache.BookCacheService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BookServiceImpl implements BookService {

    private final BookDao bookDao;
    private final CategoryDao categoryDao;
    private final FavoriteDao favoriteDao;
    private final BookInventoryDao bookInventoryDao;
    private final UserDao userDao;
    private final BookCacheService bookCacheService;

    @Autowired
    public BookServiceImpl(BookDao bookDao, CategoryDao categoryDao, 
                          FavoriteDao favoriteDao, UserDao userDao,
                          BookInventoryDao bookInventoryDao,
                          BookCacheService bookCacheService) {
        this.bookDao = bookDao;
        this.categoryDao = categoryDao;
        this.favoriteDao = favoriteDao;
        this.userDao = userDao;
        this.bookInventoryDao = bookInventoryDao;
        this.bookCacheService = bookCacheService;
    }

    @Override
    public BookDto save(BookDto bookDto) {
        Book book = convertToEntity(bookDto);
        Book savedBook = bookDao.save(book);
        bookInventoryDao.upsertStock(savedBook, bookDto.getStock());
        bookCacheService.refresh(savedBook);
        return convertToDto(savedBook, false);
    }

    @Override
    public Optional<BookDto> findById(Integer id) {
        BookDto cached = bookCacheService.getBookWithoutStock(id);
        if (cached == null) {
            return Optional.empty();
        }

        BookDto response = new BookDto();
        BeanUtils.copyProperties(cached, response);
        response.setCategory(cached.getCategory());
        response.setStatus(cached.getStatus());
        response.setStock(bookInventoryDao.getStockOrDefault(id));
        response.setFavorite(resolveFavoriteFlag(id));
        return Optional.of(response);
    }

    @Override
    public List<BookDto> findAll() {
        return bookDao.findAll().stream()
                .map(book -> convertToDto(book, false))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Integer id) {
        bookDao.softDeleteById(id);
        bookCacheService.evict(id);
    }

    @Override
    public void softDeleteById(Integer id) {
        bookDao.softDeleteById(id);
        bookCacheService.evict(id);
    }

    @Override
    public Page<BookDto> findAllPaged(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page - 1, size, Sort.by("id").ascending());
        Page<Book> bookPage = bookDao.findAllPaged(pageRequest);
        
        return bookPage.map(book -> convertToDto(book, false));
    }

    @Override
    public Page<BookDto> searchBooks(String query, Integer categoryId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page - 1, size);
        Page<Book> bookPage = bookDao.searchBooks(query, categoryId, pageRequest);
        
        return bookPage.map(book -> {
            boolean isFavorite = checkFavoriteStatus(book);
            return convertToDto(book, isFavorite);
        });
    }

    @Override
    public Page<BookDto> findByCategory(Integer categoryId, int page, int size) {
        Optional<Category> categoryOpt = categoryDao.findById(categoryId);
        if (categoryOpt.isEmpty()) {
            return new PageImpl<>(List.of());
        }
        
        PageRequest pageRequest = PageRequest.of(page - 1, size);
        Page<Book> bookPage = bookDao.findByCategory(categoryOpt.get(), pageRequest);
        
        return bookPage.map(book -> {
            boolean isFavorite = checkFavoriteStatus(book);
            return convertToDto(book, isFavorite);
        });
    }

    @Override
    public boolean isFavoriteByUser(Integer bookId, String username) {
        Optional<User> userOpt = userDao.findByUsername(username);
        Optional<Book> bookOpt = bookDao.findById(bookId);
        
        if (userOpt.isEmpty() || bookOpt.isEmpty()) {
            return false;
        }
        
        return favoriteDao.existsByUserAndBook(userOpt.get(), bookOpt.get());
    }
    
    // 辅助方法：检查当前用户是否收藏了指定书籍
    private boolean checkFavoriteStatus(Book book) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            Optional<User> currentUser = userDao.findByUsername(username);
            if (currentUser.isPresent()) {
                return favoriteDao.existsByUserAndBookId(currentUser.get(), book.getId());
            }
        } catch (Exception e) {
            // 如果获取当前用户失败，不做处理
        }
        return false;
    }

    private boolean resolveFavoriteFlag(Integer bookId) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            Optional<User> currentUser = userDao.findByUsername(username);
            if (currentUser.isPresent()) {
                return favoriteDao.existsByUserAndBookId(currentUser.get(), bookId);
            }
        } catch (Exception e) {
            // 未登录或上下文缺失时忽略
        }
        return false;
    }
    
    // 辅助方法：将实体转换为DTO
    private BookDto convertToDto(Book book, boolean isFavorite) {
        BookDto bookDto = new BookDto();
        BeanUtils.copyProperties(book, bookDto);
        
        if (book.getCategory() != null) {
            com.example.my_backend_1.dto.CategoryDto categoryDto = new com.example.my_backend_1.dto.CategoryDto();
            BeanUtils.copyProperties(book.getCategory(), categoryDto);
            bookDto.setCategory(categoryDto);
        }
        
        bookDto.setFavorite(isFavorite);
        bookDto.setStock(resolveStock(book));
        bookDto.setIsbn(book.getIsbn());
        bookDto.setStatus(book.getStatus().name());
        return bookDto;
    }
    
    // 辅助方法：将DTO转换为实体
    private Book convertToEntity(BookDto bookDto) {
        Book book = new Book();
        BeanUtils.copyProperties(bookDto, book);
        
        if (bookDto.getCategory() != null && bookDto.getCategory().getId() != null) {
            categoryDao.findById(bookDto.getCategory().getId())
                    .ifPresent(book::setCategory);
        }
        
        book.setIsbn(bookDto.getIsbn());
        
        // 设置status，如果DTO中没有设置则默认为ACTIVE
        if (bookDto.getStatus() != null) {
            try {
                book.setStatus(Book.BookStatus.valueOf(bookDto.getStatus()));
            } catch (IllegalArgumentException e) {
                book.setStatus(Book.BookStatus.ACTIVE);
            }
        } else {
            book.setStatus(Book.BookStatus.ACTIVE);
        }
        
        return book;
    }

    private int resolveStock(Book book) {
        return book.getId() != null ? bookInventoryDao.getStockOrDefault(book.getId()) : 0;
    }
} 