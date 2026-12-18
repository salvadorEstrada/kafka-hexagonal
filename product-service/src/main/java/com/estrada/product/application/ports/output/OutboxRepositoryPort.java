package com.estrada.product.application.ports.output;

import com.estrada.product.domain.model.OutboxEvent;

import java.util.List;

public interface OutboxRepositoryPort {
    void save(OutboxEvent outboxEvent);
    // Solicita un número máximo de eventos pendientes
    List<OutboxEvent> findAndLockEvents(int limit);

    // AQUÍ VA LA FIRMA DE TU MÉTODO
    void markAsFailed(Long id);

    // Elimina el registro cuando Kafka confirma el éxito
    void delete(Long id);

    long countProcessingEvents();

    long countRecentProcessingEvents();

}
