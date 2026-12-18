package com.estrada.payments.application.ports.output;

import com.estrada.payments.application.dto.PaymentProviderResult;
import com.estrada.payments.domain.model.Money;

public interface PaymentProviderPort {
    PaymentProviderResult processPayment(Money amount, String idenpotencyKey);
}
