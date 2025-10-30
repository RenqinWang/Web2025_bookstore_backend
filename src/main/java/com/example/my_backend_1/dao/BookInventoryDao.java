package com.example.my_backend_1.dao;

import com.example.my_backend_1.entity.Book;
import com.example.my_backend_1.entity.BookInventory;

import java.util.Optional;

public interface BookInventoryDao {
    BookInventory save(BookInventory inventory);
    Optional<BookInventory> findByBookId(Integer bookId);
    int getStockOrDefault(Integer bookId);
    void upsertStock(Book book, Integer stock);
}
