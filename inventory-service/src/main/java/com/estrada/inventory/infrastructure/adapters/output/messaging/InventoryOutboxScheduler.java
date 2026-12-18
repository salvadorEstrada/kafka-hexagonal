package com.estrada.inventory.infrastructure.adapters.output.messaging;

import com.estrada.inventory.infrastructure.adapters.output.messaging.dto.InventoryReservationResultEvent;
import com.estrada.inventory.infrastructure.adapters.output.persistence.InventoryOutboxEntity;
import com.estrada.inventory.infrastructure.adapters.output.persistence.InventoryOutboxStore;
import com.estrada.inventory.infrastructure.adapters.output.persistence.JpaInventoryOutboxRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class InventoryOutboxScheduler {

    private static final Logger log = LoggerFactory.getLogger(InventoryOutboxScheduler.class);

    private static final int MAX_EVENTS_PER_CYCLE = 100;
    private static final int SEND_TIMEOUT_SECONDS = 10;
    private static final int MAX_RETRY_DELAY_SECONDS = 60;

    private final InventoryOutboxStore outboxStore;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final long leaseSeconds;

    public InventoryOutboxScheduler(
            InventoryOutboxStore outboxStore,
            KafkaTemplate<String, Object> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${inventory.outbox.lease-seconds:30}")
            long leaseSeconds
    ) {
        this.outboxStore = outboxStore;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.leaseSeconds = leaseSeconds;
    }

    @Scheduled(fixedDelayString = "${inventory.outbox.poll-delay-ms:1000}")
    public void publishPendingEvents() {
        for (int i = 0; i < MAX_EVENTS_PER_CYCLE; i++) {
            Instant now = Instant.now();
            String claimToken = UUID.randomUUID().toString();

            var claimedEvent = outboxStore.claimNext(
                    now,
                    now.plusSeconds(leaseSeconds),
                    claimToken
            );

            if (claimedEvent.isEmpty()) {
                return;
            }

            publish(claimedEvent.get(), claimToken);
        }
    }

    private void publish(
            InventoryOutboxEntity outboxEvent,
            String claimToken
    ) {
        InventoryReservationResultEvent message;

        try {
            message = objectMapper.readValue(
                    outboxEvent.getPayload(),
                    InventoryReservationResultEvent.class
            );
        } catch (JsonProcessingException exception) {
            boolean markedFailed = outboxStore.markFailed(
                    outboxEvent.getEventId(),
                    claimToken,
                    exception.getMessage()
            );

            if (markedFailed) {
                log.error(
                        "Payload inválido; evento Outbox {} marcado como FAILED",
                        outboxEvent.getEventId(),
                        exception
                );
            }
            return;
        }

        try {
            kafkaTemplate.send(
                    outboxEvent.getTopic(),
                    outboxEvent.getMessageKey(),
                    message
            ).get(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);

            boolean markedSent = outboxStore.markSent(
                    outboxEvent.getEventId(),
                    claimToken,
                    Instant.now()
            );

            if (!markedSent) {
                log.warn(
                        "Kafka confirmó {}, pero esta instancia ya no posee el reclamo. "
                                + "El evento podría publicarse nuevamente.",
                        outboxEvent.getEventId()
                );
            }
        } catch (InterruptedException exception) {
            scheduleRetry(outboxEvent, claimToken, exception);
            Thread.currentThread().interrupt();
        } catch (ExecutionException exception) {
            Throwable cause = exception.getCause() != null
                    ? exception.getCause()
                    : exception;
            scheduleRetry(outboxEvent, claimToken, cause);
        } catch (TimeoutException exception) {
            scheduleRetry(outboxEvent, claimToken, exception);
        } catch (RuntimeException exception) {
            scheduleRetry(outboxEvent, claimToken, exception);
        }
    }

    private void scheduleRetry(
            InventoryOutboxEntity outboxEvent,
            String claimToken,
            Throwable failure
    ) {
        long delaySeconds = calculateRetryDelay(outboxEvent.getAttempts());

        boolean retryScheduled = outboxStore.scheduleRetry(
                outboxEvent.getEventId(),
                claimToken,
                Instant.now().plusSeconds(delaySeconds),
                failure.getMessage()
        );

        if (retryScheduled) {
            log.error(
                    "Falló la publicación de {}. Próximo intento en {} segundos.",
                    outboxEvent.getEventId(),
                    delaySeconds,
                    failure
            );
        } else {
            log.warn(
                    "No se programó el reintento de {}: el reclamo expiró "
                            + "o pertenece a otra instancia.",
                    outboxEvent.getEventId(),
                    failure
            );
        }
    }

    private long calculateRetryDelay(int attempts) {
        int exponent = Math.min(Math.max(attempts, 1), 6);
        long delaySeconds = 1L << exponent;
        return Math.min(delaySeconds, MAX_RETRY_DELAY_SECONDS);
    }
}
