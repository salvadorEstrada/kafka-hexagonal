package com.estrada.orders.application.ports.output;

import com.estrada.orders.application.dto.ProductSnapshot;

import java.util.Optional;

public interface ProductCatalogPort {
    Optional<ProductSnapshot> findBySku(String sku);
}
