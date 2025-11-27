package com.example.my_backend_1.repository;

import com.example.my_backend_1.document.BookContent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface BookContentRepository extends MongoRepository<BookContent, String> {
    Optional<BookContent> findByBookId(Integer bookId);

    void deleteByBookId(Integer bookId);
}
