package com.estrada.inventory.infrastructure.config;

import com.estrada.inventory.application.ports.input.InitializeInventoryUseCase;
import com.estrada.inventory.application.ports.input.ReleaseReservedStockUseCase;
import com.estrada.inventory.application.ports.input.ReserveStockUseCase;
import com.estrada.inventory.application.ports.output.InventoryRepositoryPort;
import com.estrada.inventory.application.service.InitializeInventoryService;

import com.estrada.inventory.application.service.ReleaseReservedStockService;
import com.estrada.inventory.application.service.ReserveStockService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConsumerConfig {
    @Bean
    InitializeInventoryUseCase initializeInventoryUseCase(InventoryRepositoryPort inventoryRepositoryPort){
        return new InitializeInventoryService(inventoryRepositoryPort);
    }
    @Bean
    ReserveStockUseCase reserveStockUseCase(
            InventoryRepositoryPort inventoryRepositoryPort
    ) {
        return new ReserveStockService(inventoryRepositoryPort);
    }
    //Tener jackson-databind en el pom.xml hace que la clase esté disponible, pero no garantiza que exista un bean de ese tipo;
    // Boot 4 usa Jackson 3 para su configuración automática.Se peude camibar pero mueve le codigo
    @Bean
    ObjectMapper objectMapper() {
        return new ObjectMapper().findAndRegisterModules();
    }

    @Bean
    ReleaseReservedStockUseCase releaseReservedStockUseCase(InventoryRepositoryPort inventoryRepositoryPort) {
        return new ReleaseReservedStockService(inventoryRepositoryPort);
    }
}
