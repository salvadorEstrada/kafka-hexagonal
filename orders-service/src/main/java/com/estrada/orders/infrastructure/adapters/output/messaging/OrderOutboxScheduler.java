package com.estrada.orders.infrastructure.adapters.output.messaging;

import com.estrada.orders.infrastructure.adapters.persistence.entity.OrderOutboxDocument;
import com.estrada.orders.infrastructure.adapters.persistence.repository.OrderOutboxStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class OrderOutboxScheduler {
    private static final Logger log =
            LoggerFactory.getLogger(OrderOutboxScheduler.class);

    private static final int MAX_EVENTS_PER_CYCLE = 100;
    private static final int SEND_TIMEOUT_SECONDS = 10;
    private static final int MAX_RETRY_DELAY_SECONDS = 60;

    private final OrderOutboxStore outboxStore;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final long leaseSeconds;

    public OrderOutboxScheduler(
            OrderOutboxStore outboxStore,
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${orders.outbox.lease-seconds:30}")
            long leaseSeconds
    ) {
        this.outboxStore = outboxStore;
        this.kafkaTemplate = kafkaTemplate;
        this.leaseSeconds = leaseSeconds;
    }

    @Scheduled(fixedDelayString = "${orders.outbox.poll-delay-ms:1000}")
    public void publishPendingEvents() {
        for (int i = 0; i < MAX_EVENTS_PER_CYCLE; i++) {
            Instant now = Instant.now();
            String claimToken = UUID.randomUUID().toString();

            OrderOutboxDocument event = outboxStore.claimNext(
                    now,
                    now.plusSeconds(leaseSeconds),
                    claimToken
            );

            if (event == null) {
                return;
            }

            publish(event, claimToken);
        }
    }

    private void publish(
            OrderOutboxDocument event,
            String claimToken
    ) {
        try {
            kafkaTemplate.send(
                    event.getTopic(),
                    event.getMessageKey(),
                    event.getPayload()
            ).get(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);

            markAsSent(event, claimToken);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            scheduleRetry(event, claimToken, exception);
        } catch (ExecutionException exception) {
            Throwable cause = exception.getCause() != null
                    ? exception.getCause()
                    : exception;

            scheduleRetry(event, claimToken, cause);
        } catch (TimeoutException exception) {
            scheduleRetry(event, claimToken, exception);
        } catch (RuntimeException exception) {
            scheduleRetry(event, claimToken, exception);
        }
    }

    private void markAsSent(
            OrderOutboxDocument event,
            String claimToken
    ) {
        boolean markedSent = outboxStore.markSent(
                event.getEventId(),
                claimToken,
                Instant.now()
        );

        if (!markedSent) {
            log.warn(
                    "Kafka confirmó el evento {}, pero el reclamo ya no pertenece "
                            + "a esta instancia. El evento podría publicarse otra vez.",
                    event.getEventId()
            );
        }
    }

    private void scheduleRetry(
            OrderOutboxDocument event,
            String claimToken,
            Throwable failure
    ) {
        long delaySeconds = calculateRetryDelay(event.getAttempts());

        boolean retryScheduled = outboxStore.scheduleRetry(
                event.getEventId(),
                claimToken,
                Instant.now().plusSeconds(delaySeconds),
                failure.getMessage()
        );

        if (retryScheduled) {
            log.error(
                    "Falló la publicación del evento Outbox {}. "
                            + "Se reintentará en {} segundos.",
                    event.getEventId(),
                    delaySeconds,
                    failure
            );
        } else {
            log.warn(
                    "No se pudo programar el reintento de {} porque el reclamo "
                            + "ya no pertenece a esta instancia.",
                    event.getEventId(),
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

/*El scheduler procesa hasta 100 eventos por ciclo. Cada publicación espera el ACK de Kafka;
solo entonces marca el documento como SENT. Si hay error, devuelve el evento a PENDING con una espera creciente, limitada a 60 segundos.
 */