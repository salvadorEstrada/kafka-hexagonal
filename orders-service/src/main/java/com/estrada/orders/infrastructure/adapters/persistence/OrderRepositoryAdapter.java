package com.estrada.orders.infrastructure.adapters.persistence;

import com.estrada.orders.application.ports.output.OrderRepositoryPort;
import com.estrada.orders.domain.model.Order;

import com.estrada.orders.infrastructure.adapters.persistence.entity.OrderDocument;
import com.estrada.orders.infrastructure.adapters.persistence.mapper.OrderPersistenceMapper;
import com.estrada.orders.infrastructure.adapters.persistence.repository.MongoOrderRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
@Component // Esta anotación pertenece legítimamente a la infraestructura
public class OrderRepositoryAdapter implements OrderRepositoryPort {
    private final MongoOrderRepository mongoOrderRepository;
    private final OrderPersistenceMapper mapper;


    public OrderRepositoryAdapter(MongoOrderRepository mongoOrderRepository, OrderPersistenceMapper mapper) {
        this.mongoOrderRepository = mongoOrderRepository;
        this.mapper = mapper;
    }

    @Override
    public Order saveOrder(Order order) {
        OrderDocument documentToSave = mapper.toDocument(order);
        OrderDocument savedDocument = mongoOrderRepository.save(documentToSave);
        return mapper.toDomain(savedDocument);
    }

    @Override
    public Optional<Order> findById(String orderId) {
        return mongoOrderRepository.findById(orderId)
                .map(mapper::toDomain);
    }
}
