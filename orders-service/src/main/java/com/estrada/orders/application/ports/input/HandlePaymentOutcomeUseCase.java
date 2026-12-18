package com.estrada.orders.application.ports.input;

import com.estrada.orders.application.dto.PaymentOutcomeResult;
import com.estrada.orders.domain.model.Order;

public interface HandlePaymentOutcomeUseCase {
    Order execute(PaymentOutcomeResult result);
}
