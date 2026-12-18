package com.estrada.orders.infrastructure.rest.dto;

import jakarta.validation.constraints.*;

//Esto reemplaza el precio que actualmente figura en OrderItemRequest. El cliente no debe poder establecerlo: Orders lo obtendrá desde Products y guardará ese valor como precio del momento de compra.
public record OrderItemRequest(
        @NotBlank(message = "El SKU es obligatorio")
        @Pattern(
                regexp = "^[A-Z0-9]{8,12}$", message= "El SKU debe ser alfanumerico de 8 a 12 caracteres en mayusculas"
        )
        String sku,
        @Positive(message = "La cantidad deb ser mayor a cero" )
        long quantity
) {
}
