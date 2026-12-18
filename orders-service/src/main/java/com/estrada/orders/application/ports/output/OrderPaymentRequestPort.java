package com.estrada.orders.application.ports.output;

import com.estrada.orders.domain.model.Order;

public interface OrderPaymentRequestPort {
    Order saveOrderAndEnqueuePaymentRequest(Order order);
}
