package com.estrada.orders.infrastructure.rest.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        String sku,
        long quantity,
        BigDecimal unitPrice,
        String currency,
        BigDecimal subtotal
) {
}
