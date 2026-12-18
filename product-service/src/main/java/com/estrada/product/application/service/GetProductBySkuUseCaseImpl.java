package com.estrada.product.application.service;

import com.estrada.product.application.ports.input.GetProductBySkuUseCase;
import com.estrada.product.application.ports.output.ProductRepositoryPort;
import com.estrada.product.domain.model.Product;
import com.estrada.product.domain.model.Sku;

import java.util.Optional;

public class GetProductBySkuUseCaseImpl implements GetProductBySkuUseCase {
    private final ProductRepositoryPort repositoryPort;

    public GetProductBySkuUseCaseImpl(ProductRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    public Optional<Product> execute(String sku) {
        return repositoryPort.findBySku(new Sku(sku));
    }
}
