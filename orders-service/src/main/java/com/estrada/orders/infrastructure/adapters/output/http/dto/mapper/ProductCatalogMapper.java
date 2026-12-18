package com.estrada.orders.infrastructure.adapters.output.http.dto.mapper;

import com.estrada.orders.application.dto.ProductSnapshot;
import com.estrada.orders.infrastructure.adapters.output.http.dto.ProductApiResponse;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductCatalogMapper {
    @Mapping(target = "active", source = "status")
    @BeanMapping(ignoreUnmappedSourceProperties = {"id", "description"})
    ProductSnapshot toSnapshot(ProductApiResponse response);
}
