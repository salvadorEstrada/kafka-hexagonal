package com.estrada.product.infrastructure.adapters.persistence;

import com.estrada.product.application.ports.output.OutboxRepositoryPort;
import com.estrada.product.domain.model.OutboxEvent;
import com.estrada.product.infrastructure.adapters.persistence.entity.OutboxEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static com.estrada.product.infrastructure.adapters.persistence.entity.OutboxEntity.fromDomain;


@Component
public class OutboxRepositoryAdapter implements OutboxRepositoryPort {

    private final JpaOutboxRepository jpaOutboxRepository;

    public OutboxRepositoryAdapter(JpaOutboxRepository jpaOutboxRepository) {
        this.jpaOutboxRepository = jpaOutboxRepository;
    }

    @Override
    public void save(OutboxEvent event) {
        this.jpaOutboxRepository.save(fromDomain(event));
    }


    @Override
    @Transactional// Abre transacción exclusiva para el bloqueo rápido
    public List<OutboxEvent> findAndLockEvents(int limit) {
           List<OutboxEntity> entities = jpaOutboxRepository.findPendingAndFailedWithLock(limit);
           if(entities.isEmpty()) return Collections.emptyList();

           for(OutboxEntity entity: entities){
               entity.setStatus("PROCESSING");
               entity.setUpdatedAt(Instant.now());
           }

           jpaOutboxRepository.saveAllAndFlush(entities);// Persiste de inmediato y libera el bloqueo de MySQL
           return entities.stream().map(OutboxEntity::toDomain).toList();

    }

    @Override
    public long countProcessingEvents() {
        return jpaOutboxRepository.countByStatus("PROCESSING");
    }


    @Override
    @Transactional(propagation= Propagation.REQUIRES_NEW)  // Abre una transacción corta exclusiva para MySQL
    public void markAsFailed(Long id) {
        jpaOutboxRepository.findById(id).ifPresent(entity ->{
            entity.setStatus("FAILED");
            entity.setUpdatedAt(Instant.now());
            jpaOutboxRepository.saveAndFlush(entity);
        } );
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW) // ¡Crucial! Spring Data JPA necesita una transacción activa para ejecutar deleteById
    public void delete(Long id) {
       jpaOutboxRepository.deleteById(id);
    }

    @Override
    public long countRecentProcessingEvents() {
        return jpaOutboxRepository.countRecentProcessingEvents();
    }

}