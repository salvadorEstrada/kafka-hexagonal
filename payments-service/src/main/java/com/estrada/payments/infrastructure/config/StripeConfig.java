package com.estrada.payments.infrastructure.config;

import com.stripe.StripeClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StripeConfig {
    @Bean
    public StripeClient stripeClient(
            @Value("${payments.stripe.secret-key}") String secretKey
    ) {
        if (secretKey == null || !secretKey.startsWith("sk_test_")) {
            throw new IllegalStateException(
                    "Payments requiere una clave secreta de Stripe de prueba (sk_test_)"
            );
        }

        return new StripeClient(secretKey);
    }

}
