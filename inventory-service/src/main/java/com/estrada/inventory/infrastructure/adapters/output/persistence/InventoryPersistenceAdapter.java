package com.estrada.inventory.infrastructure.adapters.output.persistence;

import com.estrada.inventory.application.dto.ReleaseReservedStockCommand;
import com.estrada.inventory.application.dto.ReservationResult;
import com.estrada.inventory.application.dto.ReserveStockCommand;
import com.estrada.inventory.application.ports.output.InventoryRepositoryPort;
import com.estrada.inventory.domain.models.Inventory;
import com.estrada.inventory.infrastructure.adapters.output.messaging.dto.InventoryReservationResultEvent;
import com.estrada.inventory.infrastructure.adapters.output.persistence.mappings.InventoryMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

@Component
public class InventoryPersistenceAdapter implements InventoryRepositoryPort {
    private final JpaDataInventoryRepository jpaRepository;
    private final JpaInventoryReservationRepository reservationRepository;
    private final JpaInventoryOutboxRepository outboxRepository;
    private final InventoryMapper mapper;
    private final ObjectMapper objectMapper;
    private final String reservationResultsTopic;

    public InventoryPersistenceAdapter(
            JpaDataInventoryRepository jpaRepository,
            JpaInventoryReservationRepository reservationRepository,
            JpaInventoryOutboxRepository outboxRepository,
            InventoryMapper mapper,
            ObjectMapper objectMapper,
            @Value("${inventory.kafka.reservation-results-topic}")
            String reservationResultsTopic
    ) {
        this.jpaRepository = jpaRepository;
        this.reservationRepository = reservationRepository;
        this.outboxRepository = outboxRepository;
        this.mapper = mapper;
        this.objectMapper = objectMapper;
        this.reservationResultsTopic = reservationResultsTopic;
    }

    @Override
    public void save(Inventory inventory) {
        jpaRepository.save(mapper.toEntity(inventory));
    }

    @Override
    public boolean existsBySku(String sku) {
        return jpaRepository.existsBySku(sku);
    }

    @Override
    @Transactional
    public ReservationResult reservationAtomically(ReserveStockCommand command) {
        Optional<InventoryReservationEntity> previousReservation =
                reservationRepository.findById(command.orderId());

        if (previousReservation.isPresent()) {
            InventoryReservationEntity previous = previousReservation.get();

            if (!previous.getEventId().equals(command.eventId())) {
                throw new IllegalStateException(
                        "El pedido ya tiene una reserva asociada a otro evento"
                );
            }

            return toResult(previous);
        }

        Map<String, Long> quantitiesBySku = aggregateQuantities(command);
        Map<String, InventoryEntity> inventoriesBySku = new TreeMap<>();

        jpaRepository.findAllBySkuInOrderBySku(quantitiesBySku.keySet())
                .forEach(inventory ->
                        inventoriesBySku.put(inventory.getSku(), inventory)
                );

        for (String sku : quantitiesBySku.keySet()) {
            if (!inventoriesBySku.containsKey(sku)) {
                return saveResult(
                        command,
                        false,
                        "No existe inventario para el SKU " + sku,
                        Map.of()
                );
            }
        }

        for (Map.Entry<String, Long> requested : quantitiesBySku.entrySet()) {
            InventoryEntity inventory = inventoriesBySku.get(requested.getKey());

            if (inventory.getQuantity() < requested.getValue()) {
                return saveResult(
                        command,
                        false,
                        "Stock insuficiente para el SKU " + requested.getKey(),
                        Map.of()
                );
            }
        }

        for (Map.Entry<String, Long> requested : quantitiesBySku.entrySet()) {
            InventoryEntity entity = inventoriesBySku.get(requested.getKey());
            Inventory inventory = mapper.toDomain(entity);

            inventory.reserveStock(Math.toIntExact(requested.getValue()));
            entity.setQuantity(inventory.getQuantity());
        }

        jpaRepository.saveAll(inventoriesBySku.values());

        return saveResult(command, true, null, quantitiesBySku);
    }

    @Override
    @Transactional
    public void releaseReservationAtomically(ReleaseReservedStockCommand command) {
        InventoryReservationEntity reservation =
                reservationRepository.findByOrderIdForUpdate(command.orderId())
                        .orElseThrow(() -> new IllegalStateException(
                                "No existe reserva para el pedido " + command.orderId()
                        ));

        if (!reservation.isReserved()) {
            throw new IllegalStateException(
                    "No se puede liberar una reserva que no fue concedida"
            );
        }

        if (reservation.isReleased()) {
            return;
        }

        if (reservation.getItems().isEmpty()) {
            throw new IllegalStateException(
                    "La reserva no contiene artículos para reponer"
            );
        }

        Map<String, Integer> quantitiesBySku = new TreeMap<>();
        for (InventoryReservationItem item : reservation.getItems()) {
            quantitiesBySku.merge(
                    item.getSku(),
                    item.getQuantity(),
                    Math::addExact
            );
        }

        Map<String, InventoryEntity> inventoriesBySku = new TreeMap<>();
        jpaRepository.findAllBySkuInOrderBySku(quantitiesBySku.keySet())
                .forEach(inventory ->
                        inventoriesBySku.put(inventory.getSku(), inventory)
                );

        if (!inventoriesBySku.keySet().containsAll(quantitiesBySku.keySet())) {
            throw new IllegalStateException(
                    "No se encontró todo el inventario asociado a la reserva"
            );
        }

        quantitiesBySku.forEach((sku, quantity) -> {
            InventoryEntity inventory = inventoriesBySku.get(sku);
            inventory.setQuantity(
                    Math.addExact(inventory.getQuantity(), quantity)
            );
        });

        jpaRepository.saveAll(inventoriesBySku.values());
        reservation.markReleased();
        reservationRepository.save(reservation);
    }

    private Map<String, Long> aggregateQuantities(ReserveStockCommand command) {
        Map<String, Long> quantitiesBySku = new TreeMap<>();

        for (ReserveStockCommand.Item item : command.items()) {
            long currentTotal = quantitiesBySku.getOrDefault(item.sku(), 0L);

            if (item.quantity() > Integer.MAX_VALUE - currentTotal) {
                throw new IllegalArgumentException(
                        "La cantidad solicitada excede el límite permitido para el SKU "
                                + item.sku()
                );
            }

            quantitiesBySku.put(
                    item.sku(),
                    currentTotal + item.quantity()
            );
        }

        return quantitiesBySku;
    }

    private ReservationResult saveResult(
            ReserveStockCommand command,
            boolean reserved,
            String reason,
            Map<String, Long> quantitiesBySku
    ) {
        var reservationItems = quantitiesBySku.entrySet().stream()
                .map(entry -> new InventoryReservationItem(
                        entry.getKey(),
                        Math.toIntExact(entry.getValue())
                ))
                .toList();

        InventoryReservationEntity reservation =
                new InventoryReservationEntity(
                        command.orderId(),
                        command.eventId(),
                        reserved,
                        reason,
                        reservationItems
                );

        InventoryReservationEntity savedReservation =
                reservationRepository.saveAndFlush(reservation);

        String responseEventId =
                "RESERVATION-RESULT-" + command.orderId();
        Instant occurredAt = Instant.now();

        InventoryReservationResultEvent responseEvent =
                new InventoryReservationResultEvent(
                        responseEventId,
                        command.orderId(),
                        reserved,
                        reason,
                        occurredAt
                );

        final String payload;
        try {
            payload = objectMapper.writeValueAsString(responseEvent);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "No se pudo serializar el resultado de la reserva",
                    exception
            );
        }

        InventoryOutboxEntity outboxEvent = new InventoryOutboxEntity(
                responseEventId,
                reservationResultsTopic,
                command.orderId(),
                payload,
                occurredAt
        );

        outboxRepository.saveAndFlush(outboxEvent);

        return toResult(savedReservation);
    }

    private ReservationResult toResult(InventoryReservationEntity entity) {
        return new ReservationResult(
                entity.getEventId(),
                entity.getOrderId(),
                entity.isReserved(),
                entity.getReason()
        );
    }
}
