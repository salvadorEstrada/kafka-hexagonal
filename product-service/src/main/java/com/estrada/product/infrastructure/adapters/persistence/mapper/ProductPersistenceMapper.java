package com.estrada.product.infrastructure.adapters.persistence.mapper;

import com.estrada.product.domain.model.Price;
import com.estrada.product.domain.model.Product;
import com.estrada.product.domain.model.Sku;
import com.estrada.product.infrastructure.adapters.persistence.entity.ProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

// 'componentModel = spring' hace que este mapper sea un Bean de Spring inyectable
@Mapper(componentModel = "spring")
public interface ProductPersistenceMapper {
    // 1. Mapeo de DOMINIO a INFRAESTRUCTURA (Para guardar en BD)
    @Mapping(target = "sku", source = "sku.value")
    @Mapping(target = "priceAmount", source = "price.amount")
    @Mapping(target = "priceCurrency", source = "price.currency")
    ProductEntity toEntity(Product product);

    // 2. Mapeo de INFRAESTRUCTURA a DOMINIO (Para leer de la BD)
    // Como Product se construye con Value Objects, le decimos cómo mapear los campos planos a los constructores de los Records
    @Mapping(target = "sku", source = "entity", qualifiedByName = "mapToSku")
    @Mapping(target = "price", source = "entity", qualifiedByName = "mapToPrice")
    Product toDomain(ProductEntity entity);

    // Métodos de ayuda personalizados para construir los Value Objects (Records)
    @Named("mapToSku")
    default Sku mapToSku(ProductEntity entity) {
        if (entity.getSku() == null) return null;
        return new Sku(entity.getSku());
    }

    @Named("mapToPrice")
    default Price mapToPrice(ProductEntity entity) {
        if (entity.getPriceAmount() == null) return null;
        return new Price(entity.getPriceAmount(), entity.getPriceCurrency());
    }
}
