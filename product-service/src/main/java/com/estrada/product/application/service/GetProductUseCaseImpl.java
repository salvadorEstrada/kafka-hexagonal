package com.estrada.product.application.service;

import com.estrada.product.application.ports.input.GetProductUseCase;
import com.estrada.product.application.ports.output.ProductRepositoryPort;
import com.estrada.product.domain.model.Product;

import java.util.Optional;

public class GetProductUseCaseImpl implements GetProductUseCase {
    private final ProductRepositoryPort repositoryPort;

    public GetProductUseCaseImpl(ProductRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    public Optional<Product> execute(Long id) {
        return repositoryPort.findById(id);
    }
}
