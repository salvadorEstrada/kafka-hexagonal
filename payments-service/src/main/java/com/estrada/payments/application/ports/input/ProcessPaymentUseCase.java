package com.estrada.payments.application.ports.input;

import com.estrada.payments.application.dto.PaymentResult;
import com.estrada.payments.application.dto.ProcessPaymentCommand;

public interface ProcessPaymentUseCase {
     PaymentResult execute(ProcessPaymentCommand command);
}
