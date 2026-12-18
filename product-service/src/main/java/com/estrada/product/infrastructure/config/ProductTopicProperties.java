package com.estrada.product.infrastructure.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix="product.kafka.topic")
public record ProductTopicProperties(
        @NotBlank
         String name,
         @Min(1) int partitions,
         @Min(1) short replicas,
         @NotBlank String cleanupPolicy,
         @Min(0) long retentionMs,
         @Min(1) long segmentMs,
         @Min(1) int segmentBytes,
         @Min(1) int maxMessageBytes)
{
}
