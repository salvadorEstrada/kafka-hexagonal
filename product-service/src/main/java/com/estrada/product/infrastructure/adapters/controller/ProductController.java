package com.estrada.product.infrastructure.adapters.controller;

import com.estrada.product.application.ports.input.CreateProductUseCase;
import com.estrada.product.application.ports.input.GetProductBySkuUseCase;
import com.estrada.product.application.ports.input.GetProductUseCase;
import com.estrada.product.domain.model.Product;
import com.estrada.product.infrastructure.adapters.input.rest.dto.ProductCreateRequest;
import com.estrada.product.infrastructure.adapters.input.rest.dto.ProductResponse;
import com.estrada.product.infrastructure.adapters.input.rest.dto.ProductRestMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/v1/products")
public class        ProductController {

    private final CreateProductUseCase createProductUseCase;
    private final GetProductUseCase getProductUseCase;
    private final ProductRestMapper restMapper;
    private final GetProductBySkuUseCase getProductBySkuUseCase;

    public ProductController(CreateProductUseCase createProductUseCase, GetProductUseCase getProductUseCase, ProductRestMapper restMapper, GetProductBySkuUseCase getProductBySkuUseCase) {
        this.createProductUseCase = createProductUseCase;
        this.getProductUseCase = getProductUseCase;
        this.restMapper = restMapper;
        this.getProductBySkuUseCase = getProductBySkuUseCase;
    }

            @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@RequestBody ProductCreateRequest request) {
       //Product solo se lee para poder construir la respuesta
        Product savedProduct = createProductUseCase.execute(restMapper.toCommand(request));
        ProductResponse response = restMapper.toResponse(savedProduct);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        return getProductUseCase.execute(id)
                .map(product -> ResponseEntity.ok(restMapper.toResponse(product)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/sku/{sku}")
    public ResponseEntity<ProductResponse> getProductBySku(@PathVariable String sku){
        return getProductBySkuUseCase.execute(sku)
                .map(product-> ResponseEntity.ok(restMapper.toResponse(product)))
                .orElseGet(()-> ResponseEntity.notFound().build());
        //GET /api/v1/products/sku/ABCDEF12
    }


}
