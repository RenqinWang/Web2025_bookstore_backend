package org.example.authorservice.service;

import org.example.authorservice.repository.BookRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthorLookupService {

    private final BookRepository bookRepository;

    public AuthorLookupService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public String findAuthorByTitle(String title) {
        if (title == null || title.isBlank()) {
            return null;
        }
        return bookRepository.findByTitleIgnoreCase(title)
                .map(b -> b.getAuthor())
                .orElse(null);
    }
}
