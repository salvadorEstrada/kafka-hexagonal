package com.estrada.product.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@EnableConfigurationProperties(ProductTopicProperties.class)
public class KafkaTopicConfig {
    @Bean
    NewTopic produEventsTopic(ProductTopicProperties properties){
        return TopicBuilder.name(properties.name())
                .partitions(properties.partitions())
                .replicas(properties.replicas())
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, properties.cleanupPolicy())
                .config(TopicConfig.RETENTION_MS_CONFIG, Long.toString(properties.retentionMs()))
                .config(TopicConfig.SEGMENT_MS_CONFIG, Long.toString(properties.segmentMs()))
                .config(TopicConfig.SEGMENT_BYTES_CONFIG, Integer.toString(properties.segmentBytes()))
                .config(TopicConfig.MAX_MESSAGE_BYTES_CONFIG, Integer.toString(properties.maxMessageBytes()))
                .build();

    }

}
