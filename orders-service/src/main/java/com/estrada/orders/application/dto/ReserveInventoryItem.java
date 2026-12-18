package com.estrada.orders.application.dto;

public record ReserveInventoryItem(
        String sku,
        long quantity
) {
    public ReserveInventoryItem {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("El SKU es obligatorio");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
    }
}
