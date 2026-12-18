package com.estrada.orders.infrastructure.config;

import com.estrada.orders.application.ports.input.HandlePaymentOutcomeUseCase;
import com.estrada.orders.application.ports.output.*;
import com.estrada.orders.application.service.CreateOrderService;
import com.estrada.orders.application.service.FindOrderByIdService;
import com.estrada.orders.application.service.HandleInventoryReservationResultService;
import com.estrada.orders.application.service.HandlePaymentOutcomeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class BeanOrderConfig {

    @Bean
    public Clock orderClock(){
        return Clock.systemUTC();
    }

    @Bean
    public CreateOrderService createOrderService(
            ProductCatalogPort productCatalogPort,
            OrderCreationPort orderCreationPort,
            Clock orderClock
    ) {
        return new CreateOrderService(
                productCatalogPort,
                orderCreationPort,
                orderClock
        );
    }

    @Bean
    public FindOrderByIdService findOrderByIdService(OrderRepositoryPort orderRepositoryPort) {
        return new FindOrderByIdService(orderRepositoryPort);
    }

    @Bean
    public HandleInventoryReservationResultService handleInventoryReservationResultService(
            OrderRepositoryPort orderRepositoryPort,
            OrderPaymentRequestPort orderPaymentRequestPort,
            Clock orderClock
    ) {
        return new HandleInventoryReservationResultService(
                orderRepositoryPort,
                orderPaymentRequestPort,
                orderClock
        );
    }
    //Resolver required a bean of type 'com.fasterxml.jackson.databind.ObjectMapper' that could not be found.
    //Con esta configuracion
        @Bean
        ObjectMapper objectMapper() {
            return new ObjectMapper().findAndRegisterModules();
        }

    @Bean
    public HandlePaymentOutcomeUseCase handlePaymentOutcomeUseCase(
            OrderRepositoryPort orderRepositoryPort,
            OrderInventoryReleasePort inventoryReleasePort,
            Clock orderClock
    ) {
        return new HandlePaymentOutcomeService(
                orderRepositoryPort,
                inventoryReleasePort,
                orderClock
        );
    }
}


