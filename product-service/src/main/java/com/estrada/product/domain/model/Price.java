package com.estrada.product.domain.model;

import java.math.BigDecimal;

public record Price(BigDecimal amount, String currency) {
    public Price {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("La moneda es requerida");
        }
    }

    // Método de utilidad de negocio
    public boolean isGreaterThan(Price other) {
        return this.amount.compareTo(other.amount) > 0;
    }
}
