package com.example.my_backend_1.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "book_inventory")
public class BookInventory {
    @Id
    @Column(name = "book_id")
    private Integer bookId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "book_id")
    private Book book;

    @Column(nullable = false)
    private Integer stock = 0;

    public BookInventory() {
    }

    public BookInventory(Book book, Integer stock) {
        this.book = book;
        this.bookId = book.getId();
        this.stock = stock != null ? stock : 0;
    }
}
