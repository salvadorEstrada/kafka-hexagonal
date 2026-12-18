package com.estrada.payments.infrastructure.adapters.output.messaging;

import com.estrada.payments.application.dto.PaymentResult;
import com.estrada.payments.application.ports.output.PaymentEventPublisherPort;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
@Component
public class KafkaPaymentEventPublisher implements PaymentEventPublisherPort {
   private static final int SEND_TIMEOUT_SECONDS = 10;

   private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String resultsTopic;

    public KafkaPaymentEventPublisher(ObjectMapper objectMapper, KafkaTemplate<String, String> kafkaTemplate, @Value("${payments.kafka.payment-results-topic}") String resultsTopic) {
        this.objectMapper = objectMapper;
        this.kafkaTemplate = kafkaTemplate;
        this.resultsTopic = resultsTopic;
    }


    @Override
    public void publish(PaymentResult result) {
        try{
            String payload = objectMapper.writeValueAsString(result);
            kafkaTemplate.send(resultsTopic, result.orderId(), payload)
                    .get(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        }catch (JacksonException exception){
           throw new IllegalStateException("No se pudo serializar el resultado del pago",exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Se interrumpió la publicación del resultado del pago",
                    exception
            );
        }catch (ExecutionException | TimeoutException exception) {
            throw new IllegalStateException(
                    "No se pudo publicar el resultado del pago en Kafka",
                    exception
            );
    }
 }
}
