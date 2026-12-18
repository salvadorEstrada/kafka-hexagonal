package com.estrada.payments.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class PaymentTimeConfig {
    public class PaymentConfig{
        @Bean
        public Clock paymentClock() {
            return Clock.systemUTC();
        }
    }
}
