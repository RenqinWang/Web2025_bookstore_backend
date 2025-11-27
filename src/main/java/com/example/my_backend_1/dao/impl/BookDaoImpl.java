package com.example.my_backend_1.dao.impl;

import com.example.my_backend_1.dao.BookDao;
import com.example.my_backend_1.entity.Book;
import com.example.my_backend_1.entity.Category;
import com.example.my_backend_1.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class BookDaoImpl implements BookDao {
    
    private final BookRepository bookRepository;
    
    @Autowired
    public BookDaoImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }
    
    @Override
    public Book save(Book book) {
        return bookRepository.save(book);
    }
    
    @Override
    public Optional<Book> findById(Integer id) {
        return bookRepository.findById(id);
    }
    
    @Override
    public List<Book> findAll() {
        return bookRepository.findByStatus(Book.BookStatus.ACTIVE, Pageable.unpaged()).getContent();
    }
    
    @Override
    public void deleteById(Integer id) {
        bookRepository.deleteById(id);
    }
    
    @Override
    public void softDeleteById(Integer id) {
        Optional<Book> bookOpt = bookRepository.findById(id);
        if (bookOpt.isPresent()) {
            Book book = bookOpt.get();
            book.setStatus(Book.BookStatus.DISABLED);
            bookRepository.save(book);
        }
    }
    
    @Override
    public Page<Book> findAllPaged(Pageable pageable) {
        return bookRepository.findByStatus(Book.BookStatus.ACTIVE, pageable);
    }
    
    @Override
    public Page<Book> searchBooks(String query, Integer categoryId, Pageable pageable) {
        return bookRepository.searchBooks(query, categoryId, Book.BookStatus.ACTIVE, pageable);
    }
    
    @Override
    public Page<Book> findByCategory(Category category, Pageable pageable) {
        return bookRepository.findByCategoryAndStatus(category, Book.BookStatus.ACTIVE, pageable);
    }

    @Override
    public List<Book> findByIds(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return bookRepository.findByIdIn(ids);
    }
} 