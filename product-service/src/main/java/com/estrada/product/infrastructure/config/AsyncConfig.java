package com.estrada.product.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.Semaphore;

//Con esto no se crean nuevos hilos ni nuevos semaforos
@Configuration
public class AsyncConfig {
    @Bean(name = "outboxCallbackExecutor")
    public Executor outboxCallbackExecutor(){
        SimpleAsyncTaskExecutor executor= new SimpleAsyncTaskExecutor("outbox-vt-");
        executor.setVirtualThreads(true);
        return executor;
    }

    @Bean
    public Semaphore databaseSemaphore(){
        // Máximo 5 hilos virtuales tocando MySQL al mismo tiempo para limpiar el Outbox
        return new Semaphore(5);
    }

}
