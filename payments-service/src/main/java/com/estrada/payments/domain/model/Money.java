package com.estrada.payments.domain.model;

import java.math.BigDecimal;
import java.util.Locale;

public record Money(BigDecimal amount, String currency) {
    public Money {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "El monto del pago debe ser mayor que cero"
            );
        }
        if (currency == null || !currency.matches("[A-Za-z]{3}")) {
            throw new IllegalArgumentException(
                    "La moneda debe ser un código de tres letras"
            );
        }

        currency = currency.toUpperCase(Locale.ROOT);
    }
}
