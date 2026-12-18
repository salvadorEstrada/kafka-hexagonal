package com.estrada.product.infrastructure.adapters.input.rest.dto;

import com.estrada.product.application.dto.CreateProductCommand;
import com.estrada.product.domain.model.Price;
import com.estrada.product.domain.model.Product;
import com.estrada.product.domain.model.Sku;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

// 'componentModel = "spring"' permite inyectar este mapper como un Bean de Spring en tu ProductController
@Mapper(componentModel = "spring")
public interface ProductRestMapper {
       // Convertir el objeto que llega desde la API (ProductCreateRequest) en un comando para la capa de aplicación (CreatePrdCommand).
        @Mapping(target = "status", constant = "true")
        CreateProductCommand toCommand(ProductCreateRequest request);


        // 1. TRADUCCIÓN DE ENTRADA: Request HTTP -> Modelo de Dominio
        // Como removimos el ID del request de creación, lo ignoramos explícitamente en el destino
        @Mapping(target = "id", ignore = true)
        @Mapping(target = "sku", source = "request", qualifiedByName = "requestToSku")
        @Mapping(target = "price", source = "request", qualifiedByName = "requestToPrice")
        @Mapping(target = "status", constant = "true") // Por defecto, todo producto nuevo nace activo
        Product toDomain(ProductCreateRequest request);

        // 2. TRADUCCIÓN DE SALIDA: Modelo de Dominio -> Response HTTP (JSON)
        // Extrae los datos internos de los Value Objects hacia propiedades planas para el cliente
        @Mapping(target = "sku", source = "product.sku.value")
        @Mapping(target = "priceAmount", source = "product.price.amount")
        @Mapping(target = "priceCurrency", source = "product.price.currency")
        ProductResponse toResponse(Product product);

        // Métodos personalizados para construir de forma segura tus Value Objects (Records de Java)
        @Named("requestToSku")
        default Sku requestToSku(ProductCreateRequest request) {
            if (request.sku() == null) return null;
            return new Sku(request.sku());
        }

        @Named("requestToPrice")
        default Price requestToPrice(ProductCreateRequest request) {
            if (request.priceAmount() == null) return null;
            return new Price(request.priceAmount(), request.priceCurrency());
        }

}
