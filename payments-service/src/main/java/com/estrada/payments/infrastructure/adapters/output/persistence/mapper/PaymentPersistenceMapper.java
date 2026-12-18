package com.estrada.payments.infrastructure.adapters.output.persistence.mapper;

import com.estrada.payments.domain.model.Money;
import com.estrada.payments.domain.model.Payment;
import com.estrada.payments.domain.model.PaymentStatus;
import com.estrada.payments.infrastructure.adapters.output.persistence.PaymentEntity;
import org.springframework.stereotype.Component;

@Component
public class PaymentPersistenceMapper {

    public PaymentEntity toEntity(Payment payment) {
        return new PaymentEntity(
                payment.getId(),
                payment.getOrderId(),
                payment.getAmount().amount(),
                payment.getAmount().currency(),
                payment.getStatus().name(),
                payment.getProviderPaymentId(),
                payment.getFailureReason(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }

    public Payment toDomain(PaymentEntity entity) {
        return Payment.restore(
                entity.getId(),
                entity.getOrderId(),
                new Money(entity.getAmount(), entity.getCurrency()),
                PaymentStatus.valueOf(entity.getStatus()),
                entity.getProviderPaymentId(),
                entity.getFailureReason(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
