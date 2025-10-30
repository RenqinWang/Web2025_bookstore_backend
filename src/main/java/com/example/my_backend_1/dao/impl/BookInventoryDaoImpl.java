package com.example.my_backend_1.dao.impl;

import com.example.my_backend_1.dao.BookInventoryDao;
import com.example.my_backend_1.entity.Book;
import com.example.my_backend_1.entity.BookInventory;
import com.example.my_backend_1.repository.BookInventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class BookInventoryDaoImpl implements BookInventoryDao {

    private final BookInventoryRepository bookInventoryRepository;

    @Autowired
    public BookInventoryDaoImpl(BookInventoryRepository bookInventoryRepository) {
        this.bookInventoryRepository = bookInventoryRepository;
    }

    @Override
    public BookInventory save(BookInventory inventory) {
        return bookInventoryRepository.save(inventory);
    }

    @Override
    public Optional<BookInventory> findByBookId(Integer bookId) {
        return bookInventoryRepository.findById(bookId);
    }

    @Override
    public int getStockOrDefault(Integer bookId) {
        if (bookId == null) {
            return 0;
        }
        return bookInventoryRepository.findById(bookId)
                .map(BookInventory::getStock)
                .orElse(0);
    }

    @Override
    public void upsertStock(Book book, Integer stock) {
        BookInventory inventory = bookInventoryRepository.findById(book.getId())
                .orElseGet(() -> new BookInventory(book, stock));

        inventory.setBook(book);
        inventory.setBookId(book.getId());
        if (stock != null) {
            inventory.setStock(stock);
        } else if (inventory.getStock() == null) {
            inventory.setStock(0);
        }
        bookInventoryRepository.save(inventory);
    }
}
