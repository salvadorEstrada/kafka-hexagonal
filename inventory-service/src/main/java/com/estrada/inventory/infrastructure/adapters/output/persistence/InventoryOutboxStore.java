package com.estrada.inventory.infrastructure.adapters.output.persistence;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Component
public class InventoryOutboxStore {
    private final JpaInventoryOutboxRepository repository;

    public InventoryOutboxStore(JpaInventoryOutboxRepository repository) {
        this.repository = repository;
    }

    @Transactional //mantiene el bloqueo tomado por findNextAvailableForUpdate() hasta actualizar el registro y releerlo
    public Optional<InventoryOutboxEntity> claimNext(
            Instant now,
            Instant leaseUntil,
            String claimToken
    ) {
        Optional<InventoryOutboxEntity> availableEvent =
                repository.findNextAvailableForUpdate(now);

        if (availableEvent.isEmpty()) {
            return Optional.empty();
        }

        String eventId = availableEvent.get().getEventId();

        int updatedRows = repository.claimEvent(
                eventId,
                claimToken,
                leaseUntil,
                now,
                InventoryOutboxStatus.PENDING,
                InventoryOutboxStatus.PROCESSING

        );

        if (updatedRows != 1) {
            return Optional.empty();
        }

        return repository.findById(eventId);
    }

    @Transactional
    public boolean markSent(
            String eventId,
            String claimToken,
            Instant sentAt
    ) {
        return repository.markEventSent(eventId, claimToken, sentAt,InventoryOutboxStatus.PROCESSING,InventoryOutboxStatus.SENT) == 1;
    }

    @Transactional
    public boolean scheduleRetry(
            String eventId,
            String claimToken,
            Instant nextAttemptAt,
            String error
    ) {
        return repository.scheduleEventRetry(
                eventId,
                claimToken,
                nextAttemptAt,
                limitError(error),
                InventoryOutboxStatus.PROCESSING,
                InventoryOutboxStatus.PENDING
        ) == 1;
    }

    @Transactional
    public boolean markFailed(
            String eventId,
            String claimToken,
            String error
    ) {
        return repository.markEventFailed(
                eventId,
                claimToken,
                limitError(error),
                InventoryOutboxStatus.PROCESSING,
                InventoryOutboxStatus.FAILED
        ) == 1;
    }

    private String limitError(String error) {
        if (error == null || error.isBlank()) {
            return "Error sin detalle";
        }

        return error.length() <= 1000
                ? error
                : error.substring(0, 1000);
    }
}
