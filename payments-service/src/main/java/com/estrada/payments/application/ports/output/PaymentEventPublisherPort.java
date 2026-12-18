package com.estrada.payments.application.ports.output;

import com.estrada.payments.application.dto.PaymentResult;

public interface PaymentEventPublisherPort {
    void publish(PaymentResult result);
}
