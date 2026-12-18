package com.estrada.inventory.infrastructure.adapters.input.messaging;

import com.estrada.inventory.application.ports.input.InitializeInventoryUseCase;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class KafkaInventoryEventListener {
    private final InitializeInventoryUseCase initializeInventoryUseCase;

    private final ObjectMapper objectMapper;

    public KafkaInventoryEventListener(
            InitializeInventoryUseCase initializeInventoryUseCase,
            ObjectMapper objectMapper
    ) {
        this.initializeInventoryUseCase = initializeInventoryUseCase;
        this.objectMapper = objectMapper;
    }

    @RetryableTopic(
            attempts = "3",
            backOff = @BackOff(delay = 2000, multiplier = 2.0),
            include = {
                    java.net.ConnectException.class,
                    org.springframework.dao.DataAccessException.class
            }
    )
    @KafkaListener(
            topics = "product-events",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void handleProductCreated(String payload) throws JsonProcessingException {

        if (payload == null || payload.isBlank()) {
            throw new IllegalArgumentException("El mensaje de producto está vacío");
        }

        ProductCreatedMessageDTO message =
                objectMapper.readValue(payload, ProductCreatedMessageDTO.class);

        if (message.sku() == null || message.sku().isBlank()) {
            throw new IllegalArgumentException("El evento no contiene un SKU válido");
        }
        if (message.initialStock() == null || message.initialStock() < 0) {
            throw new IllegalArgumentException(
                    "El evento contiene un stock inicial inválido"
            );
        }

        log.info("Mensaje recibido desde Kafka para el SKU: {}", message.sku());

        initializeInventoryUseCase.execute(
                message.sku(),
                message.initialStock()
        );

        log.info("Inventario inicializado para el SKU {}", message.sku());
    }

    @DltHandler
    public void handleDeadLetterQueue(
            String payload,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        log.error(
                "Mensaje enviado a DLT. Tópico: {}, offset: {}, payload: {}",
                topic,
                offset,
                payload
        );
    }

}

    // 1. Configuramos la resiliencia del tópico
//    @RetryableTopic(
//            attempts = "3",                                // Intenta procesar el mensaje 3 veces en total (el original + 2 reintentos)
//            backOff = @BackOff(delay = 2000, multiplier = 2.0), // Espera 2 segundos en el primer reintento, luego 4 segundos
//            include = { java.net.ConnectException.class, org.springframework.dao.DataAccessException.class } // Solo reintenta fallos de red/base de datos
//    )
//
//    @KafkaListener(topics = "product-events", groupId = "inventory-service-group")
//    public void handleProductCreated(String message) {
//        //Validacion preventiva nates de procesar
//        if(message == null || message.sku()== null){
//            log.error("Se recibió un evento de Kafka vacío");
//            return;
//        }
//        log.info("Mensaje recibido desde Kafka para el SKU: {}", message.sku());
//
//        try{
//            // Desatamos la ejecución del caso de uso de negocio
//            initializeInventoryUseCase.execute(message.sku(), message.initialStock());
//            log.info("Inventario inicializado exitosamente para el sku {}",message.sku());
//        }catch(IllegalArgumentException  e){
//            // Captura las reglas rotas de tu dominio (ej. SKU vacío)
//            log.error("Error de validacion de negocio al procesar SKU [{}]:  {}", message.sku(), e.getMessage());
//            // Aquí podrías enviar a un DLT (Dead Letter Topic) si fuera necesario
//        }catch(Exception e){
//            // Captura errores inesperados (ej. caídas de base de datos)
//            log.error("Error inesperado al procesar el evento de Kafka para el SKU: {}", message.sku(), e.getMessage());
//            throw e; // Volvemos a lanzar para que actúe la política de reintentos de Kafka
//
//        }
//        //initializeInventoryUseCase.execute(message.sku());
//    }
//    // 2. Este método se ejecutará automáticamente cuando se agoten los 3 intentos
//    @DltHandler
//    public void handleDeadLetterQueue(
//            ProductCreatedMessageDTO message,
//            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
//            @Header(KafkaHeaders.OFFSET) long offset) {
//
//        log.error("❌ MENSAJE ENVIADO AL DLQ: El SKU [{}] falló definitivamente después de todos los reintentos. Origen: Tópico {}, Offset {}",
//                message.sku(), topic, offset);
//
//        // Aquí podrías notificar a un sistema de monitoreo, Slack, o escribir en una tabla de auditoría.
//    }




