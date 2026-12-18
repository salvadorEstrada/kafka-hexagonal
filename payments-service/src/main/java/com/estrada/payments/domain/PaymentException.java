package com.estrada.payments.domain;

public class PaymentException extends RuntimeException{
    public PaymentException(String message){
        super(message);
    }
}
