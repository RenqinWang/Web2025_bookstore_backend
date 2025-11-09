package org.example.priceservice.service;

import org.example.priceservice.dto.PriceRequest;
import org.example.priceservice.dto.PriceResponse;
import org.example.priceservice.entity.Book;
import org.example.priceservice.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class PriceCalculationService {

    private final BookRepository bookRepository;
    private static final String DEFAULT_CURRENCY = "CNY";

    public PriceCalculationService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public PriceResponse calculate(PriceRequest request) {
        int quantity = request.getQuantity() == null ? 0 : request.getQuantity();
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be > 0");
        }

        BigDecimal unitPrice;
        if (request.getBookId() != null) {
            Book book = bookRepository.findById(request.getBookId())
                    .orElseThrow(() -> new IllegalArgumentException("bookId not found: " + request.getBookId()));
            unitPrice = book.getPrice();
        } else if (request.getUnitPrice() != null) {
            unitPrice = request.getUnitPrice();
        } else {
            throw new IllegalArgumentException("Either bookId or unitPrice must be provided");
        }

        if (unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("unitPrice must be >= 0");
        }

        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP);
        return new PriceResponse(unitPrice.setScale(2, RoundingMode.HALF_UP), quantity, subtotal, DEFAULT_CURRENCY);
    }
}
