package com.estrada.product.infrastructure.adapters.input.rest.dto;

import java.math.BigDecimal;

public record ProductResponse(
        Long id, //Es obligatorio ya que se necesitará posteriormente paara un /products/{id}
        String sku,
        String name,
        String description,
        BigDecimal priceAmount,
        String priceCurrency,
        boolean status) {
}
