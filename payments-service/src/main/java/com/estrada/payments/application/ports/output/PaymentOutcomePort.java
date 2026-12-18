package com.estrada.payments.application.ports.output;

import com.estrada.payments.application.dto.PaymentOutcomeEvent;
import com.estrada.payments.application.dto.PaymentResult;
import com.estrada.payments.domain.model.Payment;

public interface PaymentOutcomePort {
    void savePaymentAndEnqueueResult(Payment payment, PaymentOutcomeEvent event);
}
