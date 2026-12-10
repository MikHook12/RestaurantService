package ru.liga.restaurant.kitchen.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/**
 * Топик отказов кухни и повторная обработка ошибок Kafka.
 */
@Configuration
public class KafkaConfig {

    @Value("${app.kafka.order-errors-topic}")
    private String orderErrorsTopic;

    @Value("${app.kafka.partition-count}")
    private int partitions;

    @Value("${app.kafka.replica-count}")
    private int replicas;

    @Value("${app.kafka.retry-interval-ms}")
    private long retryInterval;

    /**
     * Создаёт топик отказов кухни.
     */
    @Bean
    public NewTopic kitchenOrderErrorsTopic() {
        return TopicBuilder.name(orderErrorsTopic)
                .partitions(partitions)
                .replicas(replicas)
                .build();
    }

    /**
     * Повторяет обработку при сбоях БД или отправки отказа.
     */
    @Bean
    public DefaultErrorHandler kafkaErrorHandler() {
        return new DefaultErrorHandler(new FixedBackOff(retryInterval, FixedBackOff.UNLIMITED_ATTEMPTS));
    }
}
