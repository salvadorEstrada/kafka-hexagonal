package com.estrada.product.application.ports.output;

import com.estrada.product.domain.model.Product;
import com.estrada.product.domain.model.Sku;

import java.util.Optional;

public interface ProductRepositoryPort {
    // Guarda o actualiza un producto en el sistema de persistencia
    Product save(Product product);

    // Busca un producto por su identificador único
    Optional<Product> findById(Long id);

    Optional<Product> findBySku(Sku sku);
}
