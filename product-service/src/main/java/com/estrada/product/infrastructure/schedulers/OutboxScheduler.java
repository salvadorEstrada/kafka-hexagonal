package com.estrada.product.infrastructure.schedulers;


import com.estrada.product.application.ports.output.OutboxRepositoryPort;
import com.estrada.product.domain.model.OutboxEvent;
import com.estrada.product.domain.ports.out.ProductEventPublisherPort;
import com.estrada.product.domain.events.ProductCreatedEvent; // <-- Tu evento original

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.stream.Collectors;


@Component
public class OutboxScheduler {
    private static final Logger log = LoggerFactory.getLogger(OutboxScheduler.class);
    private final OutboxRepositoryPort outboxRepositoryPort;
    private final ProductEventPublisherPort eventPublisherPort; // <-- Reubicado aquí
    private final ObjectMapper objectMapper;

    public OutboxScheduler(OutboxRepositoryPort outboxRepositoryPort, ProductEventPublisherPort eventPublisherPort, ObjectMapper objectMapper) {
        this.outboxRepositoryPort = outboxRepositoryPort;
        this.eventPublisherPort = eventPublisherPort;
        this.objectMapper = objectMapper;
    }


    @Scheduled(fixedDelay = 500) //El servidor "aparta" esos 10 eventos y libera la conexión de la base de datos de inmediato
    //@Transactional
    public void processOutbox() {
        try {
            if(outboxRepositoryPort.countProcessingEvents()> 0){
                log.warn("Backpreussure activado: Demasiados eventos en estado processing. Pausando ciclo ");
                return;
            }

            // 2. Extrae un lote pequeño y seguro (ej. 5 o 10), el schedule se lo pide a MYSQL. Evita que el Scheduler traiga demasiados datos a la memoria
            //Consulta sincrona
        List<OutboxEvent> pendingEvents = outboxRepositoryPort.findAndLockEvents(10);
        if(pendingEvents.isEmpty()) return;

            // 2. Despachamos de forma asíncrona a Kafka
        for(OutboxEvent event: pendingEvents){
            try{
                 if("PRODUCT_CREATED".equals(event.eventType())){
                     ProductCreatedEvent prodEvent = objectMapper.readValue(event.payload(),ProductCreatedEvent.class);

                     // Envía a Kafka de inmediato sin bloquear el bucle FOR
                     eventPublisherPort.publishProductCreatedAsync(prodEvent, event.id());

                 }
            }catch (Exception e){
              log.error("Error de serializacion para ID outbox {}", event.id(),e);
                // Si el JSON está roto, lo marcamos como FAILED para que no reintente en bucle infinito
                outboxRepositoryPort.markAsFailed(event.id());
            }
        }
    }catch (Throwable t) {
            log.error("[Scheduler CRÍTICO] Se capturó un error grave en el ciclo principal:", t);
        }
  }
}