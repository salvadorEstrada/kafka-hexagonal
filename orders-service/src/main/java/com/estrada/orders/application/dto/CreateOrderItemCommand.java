package com.estrada.orders.application.dto;

public record CreateOrderItemCommand(
        ////Representa cada artículo solicitado antes de conocer su precio
        String sku,
        long quantity
) {
    public CreateOrderItemCommand{
        if(sku == null || !sku.matches("^[A-Z0-9]{8,12}$")){
            throw new IllegalArgumentException("El SKU no tiene un formato válido");
        }
        if(quantity<= 0){
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
    }
}
