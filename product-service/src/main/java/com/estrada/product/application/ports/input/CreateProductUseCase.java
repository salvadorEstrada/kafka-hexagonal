package com.estrada.product.application.ports.input;

import com.estrada.product.application.dto.CreateProductCommand;
import com.estrada.product.domain.model.Product;

public interface CreateProductUseCase {

        Product execute(CreateProductCommand command);


}

