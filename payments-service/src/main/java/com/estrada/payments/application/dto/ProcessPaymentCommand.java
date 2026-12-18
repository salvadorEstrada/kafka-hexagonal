package com.estrada.payments.application.dto;

import java.math.BigDecimal;

public record ProcessPaymentCommand(
        String orderId,
        BigDecimal amount,
        String currency
) {
    public ProcessPaymentCommand{
        if(orderId== null || orderId.isBlank()){
            throw new IllegalArgumentException("EL ID del pedido es obligatorio");
        }
        if(amount==null){
            throw new IllegalArgumentException("El monto es obligatorio");
        }
        if(currency==null || currency.isBlank()){
            throw new IllegalArgumentException("La moneda e obligatoria");
        }
    }
}
