package com.example.my_backend_1.dao.impl;

import com.example.my_backend_1.dao.FavoriteDao;
import com.example.my_backend_1.entity.Book;
import com.example.my_backend_1.entity.Favorite;
import com.example.my_backend_1.entity.User;
import com.example.my_backend_1.repository.FavoriteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class FavoriteDaoImpl implements FavoriteDao {

    private final FavoriteRepository favoriteRepository;
    
    @Autowired
    public FavoriteDaoImpl(FavoriteRepository favoriteRepository) {
        this.favoriteRepository = favoriteRepository;
    }
    
    @Override
    public Favorite save(Favorite favorite) {
        return favoriteRepository.save(favorite);
    }
    
    @Override
    public Optional<Favorite> findById(Integer id) {
        return favoriteRepository.findById(id);
    }
    
    @Override
    public void deleteById(Integer id) {
        favoriteRepository.deleteById(id);
    }
    
    @Override
    public Page<Favorite> findByUser(User user, Pageable pageable) {
        return favoriteRepository.findByUser(user, pageable);
    }
    
    @Override
    public Optional<Favorite> findByUserAndBook(User user, Book book) {
        return favoriteRepository.findByUserAndBook(user, book);
    }
    
    @Override
    public boolean existsByUserAndBook(User user, Book book) {
        return favoriteRepository.existsByUserAndBook(user, book);
    }

    @Override
    public boolean existsByUserAndBookId(User user, Integer bookId) {
        return favoriteRepository.existsByUserAndBook_Id(user, bookId);
    }
    
    @Override
    public void deleteByUserAndBook(User user, Book book) {
        favoriteRepository.deleteByUserAndBook(user, book);
    }
} 