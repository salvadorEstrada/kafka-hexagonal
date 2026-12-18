package com.estrada.product.infrastructure.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.concurrent.SimpleAsyncTaskScheduler;

@Configuration
public class VirtualThreadSchedulerConfig {
    @Bean
//spring:
//  threads:
//    virtual:
//      enabled: true
//O ste método para habilitar hilos virtuales
    public TaskScheduler taskScheduler() {
        // En Spring 6.x / Boot 4.x se usa SimpleAsyncTaskScheduler para tareas concurrentes asíncronas
        SimpleAsyncTaskScheduler scheduler = new SimpleAsyncTaskScheduler();

        // Activamos explícitamente los hilos virtuales nativos de Java 25
        scheduler.setVirtualThreads(true);
        scheduler.setThreadNamePrefix("virtual-outbox-scheduler-");

        return scheduler;
    }
}
