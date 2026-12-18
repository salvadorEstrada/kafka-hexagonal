package com.estrada.orders.application.dto;

import java.math.BigDecimal;

public record ProductSnapshot(
        String sku,
        String name,
        BigDecimal priceAmount,
        String priceCurrency,
        boolean active
) {
    public ProductSnapshot {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("El SKU es obligatorio");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio");
        }
        if (priceAmount == null || priceAmount.signum() < 0) {
            throw new IllegalArgumentException("El precio debe ser válido");
        }
        if (priceCurrency == null || !priceCurrency.matches("^[A-Z]{3}$")) {
            throw new IllegalArgumentException("La moneda debe tener tres letras mayúsculas");
        }
    }

}
