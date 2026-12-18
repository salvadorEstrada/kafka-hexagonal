package com.estrada.orders.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class ProductCatalogHttpConfig {
    @Bean
    RestClient productCatalogHttpRestClient(RestClient.Builder builder, @Value("${services.products.base-url}") String baseUrl){
        return builder.baseUrl(baseUrl).build();
    }

}
