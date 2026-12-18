package com.estrada.payments.infrastructure.adapters.output.messaging;

import com.estrada.payments.infrastructure.adapters.output.persistence.ClaimedOutboxEvent;
import com.estrada.payments.infrastructure.adapters.output.persistence.PaymentOutboxStore;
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

import static org.springframework.boot.availability.AvailabilityChangeEvent.publish;

@Component
public class PaymentOutboxScheduler {
    private static final Logger log = LoggerFactory.getLogger(PaymentOutboxScheduler.class);
    private static final  int MAX_EVENTS_PER_CYCLE = 100;
    private static final int SEND_TIMEOUT_SECONDS = 60;
    private static final int MAX_RETRY_DELAY_SECONDS = 60;

    private final PaymentOutboxStore outboxStore;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String resultsTopic;
    private final long leaseSeconds;


    public PaymentOutboxScheduler(
            PaymentOutboxStore outboxStore,
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${payments.kafka.payment-results-topic}")
            String resultsTopic,
            @Value("${payments.outbox.lease-seconds:30}")
            long leaseSeconds
    ) {
        this.outboxStore = outboxStore;
        this.kafkaTemplate = kafkaTemplate;
        this.resultsTopic = resultsTopic;
        this.leaseSeconds = leaseSeconds;
    }


    @Scheduled(fixedDelayString = "${payments.outbox.poll-delay-ms:1000}")
    public void publishPendingEvents(){
        for(int i = 0; i < MAX_EVENTS_PER_CYCLE; i++){
            Instant now = Instant.now();
            UUID claimToken = UUID.randomUUID();
            var claimed = outboxStore.claimNext(
                    now,
                    now.plusSeconds(leaseSeconds),
                    claimToken
            );
            if(claimed.isEmpty()){
                return;
            }
            publish(claimed.get(), claimToken);
        }
    }
   private void publish(ClaimedOutboxEvent event, UUID claimToken){
        try{
            kafkaTemplate.send(resultsTopic, event.orderId(), event.payload())
                    .get(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        }catch(InterruptedException exception){
            scheduleRetry(event, claimToken, exception );
            Thread .currentThread().interrupt();
            return;

        }catch(ExecutionException | TimeoutException | RuntimeException exception){
            Throwable failure = exception instanceof ExecutionException
                    && exception.getCause() != null
                    ? exception.getCause():
                    exception;
            scheduleRetry(event, claimToken, failure);
            return;
        }
       boolean markedSent = outboxStore.markSent(event.id(), claimToken);
       if (!markedSent) {
           log.warn(
                   "Kafka confirmó el evento {}, pero el reclamo ya no pertenece "
                           + "a esta instancia; el evento podría publicarse otra vez.",
                   event.id()
           );
       }
   }

    private void scheduleRetry(ClaimedOutboxEvent event, UUID claimToken, Throwable failure){
        long delaySeconds = calculateRetryDelay(event.attempts());
        String error = failure.getMessage() == null
                ? failure.getClass().getSimpleName()
                : failure.getMessage();

        boolean retryScheduled = outboxStore.scheduleRetry(
                event.id(),
                claimToken,
                Instant.now().plusSeconds(delaySeconds),
                error
        );

        if(retryScheduled){
            log.error("Falló la publicacion del evento Outbox {}." + "Se intentará en {} segundos.", event.id(),delaySeconds, failure);
        }else{
            log.warn("No se programo el rintento del evento {} porque" + "el reclamo ya no pertenece a esta instancia.", event.id(), failure);
        }
    }

    private long calculateRetryDelay(int attempts){
        int exponent = Math.min(Math.max(attempts, 1), 6);
        long delaySeconds = 1L << exponent;
        return Math.min(delaySeconds, MAX_RETRY_DELAY_SECONDS);
    }

}
