package com.estrada.orders.infrastructure.adapters.controller;


import com.estrada.orders.application.ports.input.CreateOrderUseCase;
import com.estrada.orders.application.ports.input.FindOrderByIdUseCase;
import com.estrada.orders.infrastructure.rest.dto.OrderRequest;
import com.estrada.orders.infrastructure.rest.dto.OrderResponse;
import com.estrada.orders.infrastructure.rest.mapper.OrderRestMapper;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final FindOrderByIdUseCase findOrderByIdUseCase;
    private final OrderRestMapper restMapper;

    public OrderController(CreateOrderUseCase createOrderUseCase,
                           FindOrderByIdUseCase findOrderByIdUseCase,
                           OrderRestMapper restMapper) {
        this.createOrderUseCase = createOrderUseCase;
        this.findOrderByIdUseCase = findOrderByIdUseCase;
        this.restMapper = restMapper;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        var command = restMapper.toCommand(request);
        var pendidgOrder = createOrderUseCase.execute(command);

        var location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(pendidgOrder.getId())
                .toUri();

        return ResponseEntity.accepted()
                .location(location)
                .body(restMapper.toResponse(pendidgOrder));
    }


    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable String id) {
        return findOrderByIdUseCase.execute(id)
                .map(restMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}

