package org.example.priceservice.dto;

import java.math.BigDecimal;

/**
 * Request: either provide bookId + quantity, or unitPrice + quantity.
 */
public class PriceRequest {
    private Integer bookId;      // optional
    private BigDecimal unitPrice; // optional
    private Integer quantity;    // required (>0)

    public Integer getBookId() {
        return bookId;
    }

    public void setBookId(Integer bookId) {
        this.bookId = bookId;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
