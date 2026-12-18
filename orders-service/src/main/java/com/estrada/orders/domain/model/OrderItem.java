package com.estrada.orders.domain.model;

import java.math.BigDecimal;

public record OrderItem(
        String sku,
        long quantity,
        BigDecimal unitPrice,
        String currency
){
    public OrderItem{
        if(sku == null || sku.isBlank()){
            throw new IllegalArgumentException("El SKU es obligatorio");
        }
        if(quantity <= 0){
            throw  new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
        if(unitPrice== null || unitPrice.signum() < 0){
            throw new IllegalArgumentException("EL precio debe de ser válido");
        }
        if(currency== null || !currency.matches("[A-Z]{3}")){
            throw new IllegalArgumentException("La moneda debe des ser un codigo de tres letras en mayuscula");
        }
        }
    public BigDecimal subtotal(){
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}


