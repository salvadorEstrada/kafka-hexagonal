package com.estrada.payments.application.service;

import com.estrada.payments.application.dto.*;
import com.estrada.payments.application.ports.input.ProcessPaymentUseCase;
import com.estrada.payments.application.ports.output.PaymentEventPublisherPort;
import com.estrada.payments.application.ports.output.PaymentOutcomePort;
import com.estrada.payments.application.ports.output.PaymentProviderPort;
import com.estrada.payments.application.ports.output.PaymentRepositoryPort;
import com.estrada.payments.domain.model.Money;
import com.estrada.payments.domain.model.Payment;
import com.estrada.payments.domain.model.PaymentStatus;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.UUID;

@Component
public class ProcessPaymentService implements ProcessPaymentUseCase {

    private final PaymentProviderPort paymentProvider;
    private final PaymentRepositoryPort paymentRepository;
    private final PaymentOutcomePort paymentOutcomePort;
    private final Clock clock;

    public ProcessPaymentService(
            PaymentProviderPort paymentProvider,
            PaymentRepositoryPort paymentRepository,
            PaymentEventPublisherPort eventPublisher,
            PaymentOutcomePort paymentOutcomePort,
            Clock clock
    ) {
        this.paymentProvider = paymentProvider;
        this.paymentRepository = paymentRepository;
        this.paymentOutcomePort = paymentOutcomePort;
        this.clock = clock;
    }

    @Override
    public PaymentResult execute(ProcessPaymentCommand command) {
        Payment payment = paymentRepository.findByOrderId(command.orderId())
                .orElseGet(() -> createPendingPayment(command));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            return toResult(payment);
        }

        paymentRepository.save(payment);

        PaymentProviderResult providerResult = paymentProvider.processPayment(
                payment.getAmount(),
                payment.getId()
        );

        applyProviderResult(payment, providerResult);

        PaymentResult result = toResult(payment);

        if (payment.getStatus() == PaymentStatus.SUCCEEDED || payment.getStatus() == PaymentStatus.FAILED) {
            PaymentOutcomeEvent  event = new PaymentOutcomeEvent(
                    UUID.randomUUID().toString(),
                    payment.getId(),
                    payment.getOrderId(),
                    payment.getStatus().name(),
                    payment.getFailureReason(),
                    payment.getUpdatedAt()
            );
            paymentOutcomePort.savePaymentAndEnqueueResult(payment, event);
        }else{
            paymentRepository.save(payment);
        }
        return result;
    }

    private Payment createPendingPayment(ProcessPaymentCommand command) {
        Money amount = new Money(command.amount(), command.currency());

        return Payment.createPending(
                UUID.randomUUID().toString(),
                command.orderId(),
                amount,
                clock.instant()
        );
    }

    private void applyProviderResult(
            Payment payment,
            PaymentProviderResult providerResult
    ) {
        if (providerResult.status() == PaymentProviderStatus.FAILED) {
            payment.markFailed(providerResult.failureReason(), clock.instant());
            return;
        }

        payment.markProcessing(
                providerResult.providerPaymentId(),
                clock.instant()
        );

        if (providerResult.status() == PaymentProviderStatus.SUCCEEDED) {
            payment.markSucceeded(clock.instant());
        }
    }

    private PaymentResult toResult(Payment payment) {
        return new PaymentResult(
                payment.getId(),
                payment.getOrderId(),
                payment.getStatus(),
                payment.getFailureReason()
        );
    }
}
