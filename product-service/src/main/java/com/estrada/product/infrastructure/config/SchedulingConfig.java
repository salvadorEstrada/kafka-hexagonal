package com.estrada.product.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling // <-- Activa el soporte para @Scheduled en todo el proyecto
public class SchedulingConfig {
    // Clase de configuración pura para mantener el desacoplamiento
}
