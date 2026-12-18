package com.estrada.product.application.dto;



import java.math.BigDecimal;

public record CreateProductCommand(
         String sku,         // Usamos el Value Object
         String name,
         String description,
         BigDecimal priceAmount,
         String priceCurrency,
         Boolean status,// Usamos el Value Object
         Integer initialStock
) {
}
