package com.estrada.product.application.ports.input;

import com.estrada.product.domain.model.Product;

import java.util.Optional;

public interface GetProductUseCase {
    Optional<Product> execute(Long id);
}
