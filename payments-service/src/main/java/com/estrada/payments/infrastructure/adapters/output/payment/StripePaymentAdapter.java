package com.estrada.payments.infrastructure.adapters.output.payment;

import com.estrada.payments.application.dto.PaymentProviderResult;
import com.estrada.payments.application.dto.PaymentProviderStatus;
import com.estrada.payments.application.ports.output.PaymentProviderPort;
import com.estrada.payments.domain.model.Money;
import com.stripe.StripeClient;
import com.stripe.exception.CardException;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.net.RequestOptions;
import com.stripe.param.PaymentIntentCreateParams;
import org.springframework.stereotype.Component;

import java.util.Currency;

@Component
public class StripePaymentAdapter implements PaymentProviderPort {
    private static final String TEST_PAYMENT_METHOD = "pm_card_visa";
    //private static final String TEST_PAYMENT_METHOD= "pm_card_chargeDeclined";
    private final StripeClient stripeClient;

    public StripePaymentAdapter(StripeClient stripeClient){
        this.stripeClient= stripeClient;
    }


    @Override
    public PaymentProviderResult processPayment(Money amount, String idenpotencyKey) {
        long amountInMinorUnits = toMinorUnits(amount);

        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amountInMinorUnits)
                .setCurrency(amount.currency().toLowerCase())
                .setPaymentMethod(TEST_PAYMENT_METHOD)
                .setConfirm(true)
                .setAutomaticPaymentMethods(//Metodos automaticos de pago compatibles
                        PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                .setEnabled(true)
                                .setAllowRedirects(PaymentIntentCreateParams.AutomaticPaymentMethods.AllowRedirects.NEVER)
                                .build()
                )
                .build();
        RequestOptions requestOptions = RequestOptions.builder()
                .setIdempotencyKey(idenpotencyKey)
                .build();

        try {
            PaymentIntent intent = stripeClient.v1()
                    .paymentIntents()
                    .create(params, requestOptions);
            return toProviderResult(intent);

        } catch (CardException exception) {
            String reason = exception.getMessage();

            if (reason == null || reason.isBlank()) {
                reason = "Stripe rechazó el método de pago";
            }

            return new PaymentProviderResult(
                    null,
                    PaymentProviderStatus.FAILED,
                    reason
            );

        } catch (StripeException exception) {
            throw new IllegalStateException(
                    "Stripe no pudo procesar el pago",
                    exception
            );
        }
    }
      private long toMinorUnits(Money money){
        Currency currency = Currency.getInstance(money.currency());
        if(currency.getDefaultFractionDigits() != 2){
            throw  new IllegalArgumentException("Este adaptador de ejemplo solo admite monedas de dos decimales");
        }
        return money.amount()
                .movePointRight(2)
                .longValueExact();
      }
    private PaymentProviderResult toProviderResult(PaymentIntent intent) {
        return switch (intent.getStatus()) {
            case "succeeded" -> new PaymentProviderResult(
                    intent.getId(),
                    PaymentProviderStatus.SUCCEEDED,
                    null
            );
            case "canceled", "requires_payment_method" -> new PaymentProviderResult(
                    intent.getId(),
                    PaymentProviderStatus.FAILED,
                    failureReason(intent)
            );
            default -> new PaymentProviderResult(
                    intent.getId(),
                    PaymentProviderStatus.PROCESSING,
                    null
            );
        };
    }
    private String failureReason(PaymentIntent intent) {
        if (intent.getLastPaymentError() != null
                && intent.getLastPaymentError().getMessage() != null) {
            return intent.getLastPaymentError().getMessage();
        }

        return "Stripe no pudo completar el pago";
    }

}

