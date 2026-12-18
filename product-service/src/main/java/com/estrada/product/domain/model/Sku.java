package com.estrada.product.domain.model;

public record Sku(String value) {
    public Sku {
        // Validación de negocio en el constructor compacto
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("El SKU no puede estar vacío");
        }
        if (!value.matches("^[A-Z0-9]{8,12}$")) {
            throw new IllegalArgumentException("El SKU debe ser alfanumérico de 8 a 12 caracteres en mayúsculas");
        }
    }
}
