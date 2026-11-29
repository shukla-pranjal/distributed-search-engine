/*
 * Copyright (c) 2025-2026 Pranjal Kumar Shukla (https://github.com/shukla-pranjal/distributed-search-engine)
 *
 * PROPRIETARY AND INTELLECTUAL PROPERTY NOTICE.
 * All rights reserved. Unauthorized copying, cloning, modification, distribution,
 * re-branding, or claiming ownership of this project or any portion thereof,
 * via any medium is strictly prohibited.
 */
package com.crawler.web_crawler.config;

import com.crawler.web_crawler.exception.PermanentCrawlException;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.util.backoff.FixedBackOff;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class KafkaConfig {

    public static final String TOPIC_DEFAULT = "url-queue";
    public static final String TOPIC_HIGH = "url-queue-high";
    public static final String TOPIC_DEFAULT_DLT = "url-queue-dlt";
    public static final String TOPIC_HIGH_DLT = "url-queue-high-dlt";

    @Bean
    public NewTopic defaultTopic() {
        return TopicBuilder.name(TOPIC_DEFAULT)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic highPriorityTopic() {
        return TopicBuilder.name(TOPIC_HIGH)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic defaultDltTopic() {
        return TopicBuilder.name(TOPIC_DEFAULT_DLT)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic highDltTopic() {
        return TopicBuilder.name(TOPIC_HIGH_DLT)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public CommonErrorHandler errorHandler(KafkaTemplate<Object, Object> kafkaTemplate) {
        // Create the DLT recoverer
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate);
        
        // Create error handler with 3 retries (total 4 attempts) and 1-second backoff
        DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 3));
        
        // Classify exceptions: Permanent exceptions will not trigger retries and go straight to DLT
        errorHandler.addNotRetryableExceptions(PermanentCrawlException.class);
        
        return errorHandler;
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, String> kafkaListenerContainerFactory(
            ConsumerFactory<String, String> consumerFactory,
            CommonErrorHandler errorHandler,
            @Value("${spring.kafka.listener.concurrency:3}") int concurrency) {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, String>();
        factory.setConsumerFactory(consumerFactory);
        factory.setConcurrency(concurrency);
        factory.setCommonErrorHandler(errorHandler);

        // Kafka consumer loops run on virtual threads; concurrency remains bounded by the
        // configured listener count and Kafka partition assignment.
        var executor = new SimpleAsyncTaskExecutor("kafka-listener-");
        executor.setVirtualThreads(true);
        factory.getContainerProperties().setListenerTaskExecutor(executor);
        return factory;
    }
}
