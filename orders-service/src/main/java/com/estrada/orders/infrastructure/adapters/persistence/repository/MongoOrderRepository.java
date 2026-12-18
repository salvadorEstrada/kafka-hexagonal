package com.estrada.orders.infrastructure.adapters.persistence.repository;


import com.estrada.orders.infrastructure.adapters.persistence.entity.OrderDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MongoOrderRepository extends MongoRepository<OrderDocument, String> {

}
