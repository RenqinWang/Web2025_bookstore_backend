package org.example.priceservice.dto;

import java.math.BigDecimal;

public record PriceResponse(BigDecimal unitPrice, int quantity, BigDecimal subtotal, String currency) {
}
