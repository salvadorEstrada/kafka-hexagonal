package com.estrada.payments.application.dto;

public record PaymentProviderResult(
        String providerPaymentId,
        PaymentProviderStatus status,
        String failureReason
) {

    public PaymentProviderResult {
        if (status == null) {
            throw new IllegalArgumentException(
                    "El estado devuelto por el proveedor es obligatorio"
            );
        }

        if (status != PaymentProviderStatus.FAILED
                && (providerPaymentId == null || providerPaymentId.isBlank())) {
            throw new IllegalArgumentException(
                    "La referencia del proveedor es obligatoria para un pago procesado"
            );
        }

        if (status == PaymentProviderStatus.FAILED
                && (failureReason == null || failureReason.isBlank())) {
            throw new IllegalArgumentException(
                    "El proveedor debe indicar el motivo del fallo"
            );
        }
    }
}

//    public PaymentProviderResult {
//        if (providerPaymentId == null || providerPaymentId.isBlank()) {
//            throw new IllegalArgumentException(
//                    "La referencia del proveedor es obligatoria"
//            );
//        }
//        if (status == null) {
//            throw new IllegalArgumentException(
//                    "El estado devuelto por el proveedor es obligatorio"
//            );
//        }
//        if (status == PaymentProviderStatus.FAILED
//                && (failureReason == null || failureReason.isBlank())) {
//            throw new IllegalArgumentException(
//                    "El proveedor debe indicar el motivo del fallo"
//            );
//        }
//    }

