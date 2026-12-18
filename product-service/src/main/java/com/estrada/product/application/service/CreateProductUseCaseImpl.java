package com.estrada.product.application.service;

import com.estrada.product.application.dto.CreateProductCommand;
import com.estrada.product.application.ports.input.CreateProductUseCase;
import com.estrada.product.application.ports.output.OutboxRepositoryPort;
import com.estrada.product.application.ports.output.ProductRepositoryPort;
import com.estrada.product.domain.events.ProductCreatedEvent;
import com.estrada.product.domain.model.OutboxEvent;
import com.estrada.product.domain.model.Price;
import com.estrada.product.domain.model.Product;
import com.estrada.product.domain.model.Sku;
import jakarta.transaction.Transactional;
import tools.jackson.databind.ObjectMapper;

public class CreateProductUseCaseImpl implements CreateProductUseCase {
    private final ProductRepositoryPort repositoryPort;
    //private final ProductEventPublisherPort eventPublisherPort;//reemplazar por OutboxRepositoryPort
    private final OutboxRepositoryPort outboxRepositoryPort;
    private final ObjectMapper objectMapper;

    public CreateProductUseCaseImpl(ProductRepositoryPort repositoryPort, OutboxRepositoryPort outboxRepository, ObjectMapper objectMapper) {
        this.repositoryPort = repositoryPort;
        this.outboxRepositoryPort = outboxRepository;
        this.objectMapper = objectMapper;
    }


    @Override
    @Transactional // 2. CRUCIAL: Asegura que si uno falla, se aplique rollback a ambos en MySQL 8
    public Product execute(CreateProductCommand command) {
        // 1. Guardar en BD usando el puerto de persistencia(Solo campos  product)
        Product prod = new Product(
                null, // si el ID se genera al persistir
                new Sku(command.sku()),
                command.name(),
                command.description(),
                new Price(command.priceAmount(),
                        command.priceCurrency()),
                Boolean.TRUE.equals(command.status())
               //initialStock NO persite
        );

        Product saveProduct = repositoryPort.save(prod);
        // 2. En lugar de publicar a Kafka creamos el rgistro Outbox
        try{
            //Creamos el evento estructurado de negocio
            ProductCreatedEvent event = new ProductCreatedEvent(
                    saveProduct.getId().toString(),
                    saveProduct.getSku().value(),
                    saveProduct.getName(),
                    command.initialStock()//va a kafka


            );
           //Generar evento y serializamos a texto Json
            String jsonPayload = objectMapper.writeValueAsString(event);
            //Crear la entidad Outbox de dominio
            OutboxEvent outboxEvent = new OutboxEvent(
                    "Product",
                    saveProduct.getId().toString(),
                    "PRODUCT_CREATED",
                    jsonPayload
            );
            //Guardamos en la tabla Outbox bajo la misma transaccion
            outboxRepositoryPort.save(outboxEvent);

        }catch(Exception e){
            // Si la serialización o el guardado del outbox falla, la transacción aborta
            // y el producto tampoco se guardará en la BD, manteniendo la consistencia total.
            throw new IllegalArgumentException("Error al rgistrar el evento en el outbox local",e);
        }
        //eventPublisherPort.publishProductCreated(event);

        //return repositoryPort.save(product);
        return  saveProduct;
    }

}
