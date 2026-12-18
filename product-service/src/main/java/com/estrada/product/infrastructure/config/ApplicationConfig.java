package com.estrada.product.infrastructure.config;

import com.estrada.product.application.ports.input.CreateProductUseCase;
import com.estrada.product.application.ports.input.GetProductBySkuUseCase;
import com.estrada.product.application.ports.input.GetProductUseCase;
import com.estrada.product.application.ports.output.OutboxRepositoryPort;
import com.estrada.product.application.ports.output.ProductRepositoryPort;

import com.estrada.product.application.service.CreateProductUseCaseImpl;
import com.estrada.product.application.service.GetProductBySkuUseCaseImpl;
import com.estrada.product.application.service.GetProductUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class ApplicationConfig {

    @Bean
    CreateProductUseCase createProductUseCase(ProductRepositoryPort repositoryPort, OutboxRepositoryPort outboxRepository, ObjectMapper mapper){
        return new CreateProductUseCaseImpl(repositoryPort, outboxRepository, mapper);
    }


    @Bean
    GetProductUseCase getProductUseCase(ProductRepositoryPort repositoryPort){
        return new GetProductUseCaseImpl(repositoryPort);
    }

    @Bean
    GetProductBySkuUseCase getProductBySkuUseCase(ProductRepositoryPort repositoryPort){
        return new GetProductBySkuUseCaseImpl(repositoryPort);
    }


}
