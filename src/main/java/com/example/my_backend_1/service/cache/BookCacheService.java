package com.example.my_backend_1.service.cache;

import com.example.my_backend_1.dao.BookDao;
import com.example.my_backend_1.dto.BookDto;
import com.example.my_backend_1.dto.CategoryDto;
import com.example.my_backend_1.entity.Book;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@CacheConfig(cacheNames = "book:details")
public class BookCacheService {

    private final BookDao bookDao;

    @Autowired
    public BookCacheService(BookDao bookDao) {
        this.bookDao = bookDao;
    }

    @Cacheable(key = "#id", unless = "#result == null")
    public BookDto getBookWithoutStock(Integer id) {
        Optional<Book> bookOpt = bookDao.findById(id);
        return bookOpt.map(this::mapToBookDtoWithoutStock).orElse(null);
    }

    @CachePut(key = "#book.id", unless = "#result == null")
    public BookDto refresh(Book book) {
        if (book == null || book.getId() == null) {
            return null;
        }
        return mapToBookDtoWithoutStock(book);
    }

    @CacheEvict(key = "#id")
    public void evict(Integer id) {
        // 采用注解驱动，无需显式逻辑
    }

    @CacheEvict(allEntries = true)
    public void evictAll() {
        // 采用注解驱动，无需显式逻辑
    }

    private BookDto mapToBookDtoWithoutStock(Book book) {
        BookDto dto = new BookDto();
        BeanUtils.copyProperties(book, dto);
        dto.setStatus(book.getStatus() != null ? book.getStatus().name() : null);
        dto.setStock(null);
        dto.setFavorite(false);
        if (book.getCategory() != null) {
            CategoryDto categoryDto = new CategoryDto();
            BeanUtils.copyProperties(book.getCategory(), categoryDto);
            dto.setCategory(categoryDto);
        }
        return dto;
    }
}
