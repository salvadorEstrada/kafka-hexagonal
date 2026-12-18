package com.estrada.product.infrastructure.adapters.persistence;

import com.estrada.product.application.ports.output.ProductRepositoryPort;
import com.estrada.product.domain.model.Product;
import com.estrada.product.domain.model.Sku;
import com.estrada.product.infrastructure.adapters.persistence.entity.ProductEntity;
import com.estrada.product.infrastructure.adapters.persistence.mapper.ProductPersistenceMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;
@Component
public class ProductPersistenceAdapter implements ProductRepositoryPort {
    private final JpaProductRepository jpaRepository;
    private final ProductPersistenceMapper mapper; // Inyectamos el mapper automático

    public ProductPersistenceAdapter(JpaProductRepository jpaRepository, ProductPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Product save(Product product) {
        // Conversión limpia en una sola línea gracias a MapStruct
        ProductEntity entityToSave = mapper.toEntity(product);

        ProductEntity savedEntity = jpaRepository.save(entityToSave);

        // Conversión de vuelta al Dominio en una sola línea
        return mapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Product> findById(Long id) {
        ProductEntity entityGetId = jpaRepository.findById(id).orElseThrow(()-> new IllegalArgumentException("Don't exist a product with ID "+id));
        return Optional.of(mapper.toDomain(entityGetId));
    }

    @Override
    public Optional<Product> findBySku(Sku sku) {
        return jpaRepository.findBySku(sku.value())
                .map(mapper::toDomain);
    }


}
