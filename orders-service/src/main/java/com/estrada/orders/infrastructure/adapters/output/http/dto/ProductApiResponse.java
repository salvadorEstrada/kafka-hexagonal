package com.estrada.orders.infrastructure.adapters.output.http.dto;

import java.math.BigDecimal;

public record ProductApiResponse(
        Long id,
        String sku,
        String name,
        String description,
        BigDecimal priceAmount,
        String priceCurrency,
        boolean status
) {

}
