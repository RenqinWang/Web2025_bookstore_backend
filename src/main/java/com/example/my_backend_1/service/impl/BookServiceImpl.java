package com.example.my_backend_1.service.impl;

import com.example.my_backend_1.dao.BookDao;
import com.example.my_backend_1.dao.CategoryDao;
import com.example.my_backend_1.dao.FavoriteDao;
import com.example.my_backend_1.dao.UserDao;
import com.example.my_backend_1.document.BookContent;
import com.example.my_backend_1.dto.BookDto;
import com.example.my_backend_1.entity.Book;
import com.example.my_backend_1.entity.Category;
import com.example.my_backend_1.entity.User;
import com.example.my_backend_1.repository.BookContentRepository;
import com.example.my_backend_1.service.BookService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BookServiceImpl implements BookService {

    private final BookDao bookDao;
    private final CategoryDao categoryDao;
    private final FavoriteDao favoriteDao;
    private final UserDao userDao;
    private final BookContentRepository bookContentRepository;

    @Autowired
    public BookServiceImpl(BookDao bookDao, CategoryDao categoryDao, 
                          FavoriteDao favoriteDao, UserDao userDao,
                          BookContentRepository bookContentRepository) {
        this.bookDao = bookDao;
        this.categoryDao = categoryDao;
        this.favoriteDao = favoriteDao;
        this.userDao = userDao;
        this.bookContentRepository = bookContentRepository;
    }

    @Override
    public BookDto save(BookDto bookDto) {
        Book book = convertToEntity(bookDto);
        Book savedBook = bookDao.save(book);
        syncBookContent(savedBook, bookDto);
        return convertToDto(savedBook, false);
    }

    @Override
    public Optional<BookDto> findById(Integer id) {
        return bookDao.findById(id)
                .map(book -> {
                    boolean isFavorite = false;
                    // 尝试获取当前登录用户
                    try {
                        String username = SecurityContextHolder.getContext().getAuthentication().getName();
                        Optional<User> currentUser = userDao.findByUsername(username);
                        if (currentUser.isPresent()) {
                            isFavorite = favoriteDao.existsByUserAndBook(currentUser.get(), book);
                        }
                    } catch (Exception e) {
                        // 如果获取当前用户失败，不做处理
                    }
                    return convertToDto(book, isFavorite);
                });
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
    }

    @Override
    public void softDeleteById(Integer id) {
        bookDao.softDeleteById(id);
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

    @Override
    public List<BookDto> findByIds(List<Integer> bookIds) {
        if (bookIds == null || bookIds.isEmpty()) {
            return List.of();
        }

        Map<Integer, Integer> order = new HashMap<>();
        for (int i = 0; i < bookIds.size(); i++) {
            order.putIfAbsent(bookIds.get(i), i);
        }

        List<Book> books = bookDao.findByIds(bookIds);

        return books.stream()
                .sorted((a, b) -> Integer.compare(
                        order.getOrDefault(a.getId(), Integer.MAX_VALUE),
                        order.getOrDefault(b.getId(), Integer.MAX_VALUE)))
                .map(book -> convertToDto(book, checkFavoriteStatus(book)))
                .collect(Collectors.toList());
    }
    
    // 辅助方法：检查当前用户是否收藏了指定书籍
    private boolean checkFavoriteStatus(Book book) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            Optional<User> currentUser = userDao.findByUsername(username);
            if (currentUser.isPresent()) {
                return favoriteDao.existsByUserAndBook(currentUser.get(), book);
            }
        } catch (Exception e) {
            // 如果获取当前用户失败，不做处理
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
        
        applyMongoContent(bookDto, book);

        bookDto.setFavorite(isFavorite);
        bookDto.setStock(book.getStock());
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
        
        book.setStock(bookDto.getStock());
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

    private void applyMongoContent(BookDto bookDto, Book book) {
        if (book.getId() == null) {
            return;
        }

        bookContentRepository.findByBookId(book.getId())
                .ifPresent(content -> copyContent(content, bookDto));
    }

    private void copyContent(BookContent content, BookDto bookDto) {
        if (content.getCoverUrl() != null) {
            bookDto.setCoverUrl(content.getCoverUrl());
        }
        if (content.getDescription() != null) {
            bookDto.setDescription(content.getDescription());
        }
    }

    private void syncBookContent(Book savedBook, BookDto source) {
        if (savedBook.getId() == null || source == null) {
            return;
        }

        boolean hasCover = source.getCoverUrl() != null && !source.getCoverUrl().isBlank();
        boolean hasDescription = source.getDescription() != null && !source.getDescription().isBlank();

        if (!hasCover && !hasDescription) {
            bookContentRepository.deleteByBookId(savedBook.getId());
            return;
        }

        BookContent content = bookContentRepository.findByBookId(savedBook.getId())
                .orElseGet(() -> BookContent.builder().bookId(savedBook.getId()).build());
        content.setCoverUrl(source.getCoverUrl());
        content.setDescription(source.getDescription());
        bookContentRepository.save(content);
    }
} 