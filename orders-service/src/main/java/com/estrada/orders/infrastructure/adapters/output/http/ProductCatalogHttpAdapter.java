package com.estrada.orders.infrastructure.adapters.output.http;

import com.estrada.orders.application.dto.ProductSnapshot;
import com.estrada.orders.application.ports.output.ProductCatalogPort;
import com.estrada.orders.infrastructure.adapters.output.http.dto.ProductApiResponse;
import com.estrada.orders.infrastructure.adapters.output.http.dto.mapper.ProductCatalogMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Component
public class ProductCatalogHttpAdapter implements ProductCatalogPort {
    private final RestClient restClient;
    private final ProductCatalogMapper mapper;

    public ProductCatalogHttpAdapter(RestClient restClient, ProductCatalogMapper mapper) {
        this.restClient = restClient;
        this.mapper = mapper;
    }


    @Override
    public Optional<ProductSnapshot> findBySku(String sku) {
        ProductApiResponse response = restClient.get()
                .uri("/v1/products/sku/{sku}",sku)
                .retrieve()
                .onStatus(status->status.value()==404,(request, clienteResponse)->{} )
                .body(ProductApiResponse.class);

        return Optional.ofNullable(response).map(mapper::toSnapshot);
    }
}
