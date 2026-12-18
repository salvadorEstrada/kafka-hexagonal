package com.estrada.product.infrastructure.adapters.output.messaging;

import com.estrada.product.application.ports.output.OutboxRepositoryPort;
import com.estrada.product.domain.events.ProductCreatedEvent;
import com.estrada.product.domain.ports.out.ProductEventPublisherPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.*;


@Component
public class KafkaProductEventAdapter implements ProductEventPublisherPort {//Es correcto que implemente de una interface que esta en el dominio
    // 1. Definimos la constante del Logger para esta clase
    private static final Logger log = LoggerFactory.getLogger(KafkaProductEventAdapter.class);
    private static final String TOPIC = "product-events";

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final OutboxRepositoryPort outboxRepository;
    // Este semáforo es lo ÚNICO que necesitas para que los hilos virtuales
    // no saturen el pool de conexiones de MySQL (HikariCP)
    private final Semaphore databaseSemaphore;
    // Spring inyectará automáticamente su ejecutor de Hilos Virtuales global aquí
        private final Executor outboxCallbackExecutor;

    public KafkaProductEventAdapter(KafkaTemplate<String, Object> kafkaTemplate,
                                    OutboxRepositoryPort outboxRepository,
                                    Semaphore databaseSemaphore, @Qualifier("outboxCallbackExecutor") Executor outboxCallbackExecutor) {
        this.kafkaTemplate = kafkaTemplate;
        this.outboxRepository = outboxRepository;
        this.databaseSemaphore = databaseSemaphore;
        this.outboxCallbackExecutor = outboxCallbackExecutor;
    }


    @Override
    public void publishProductCreatedAsync(ProductCreatedEvent event, Long outboxId) {

     kafkaTemplate.send(TOPIC, event.sku(),event)
             .whenCompleteAsync((result, sendError)->{ //Call-> back (result, exec)
                 try{
                     databaseSemaphore.acquire();
                     try{
                         if(sendError != null){
                            outboxRepository.markAsFailed(outboxId);
                         }else{
                             outboxRepository.delete(outboxId);
                         }
                     }finally {
                         databaseSemaphore.release();
                     }
                 }catch (InterruptedException e){
                     Thread.currentThread().interrupt();
                 }
             }, outboxCallbackExecutor);
     }
}




