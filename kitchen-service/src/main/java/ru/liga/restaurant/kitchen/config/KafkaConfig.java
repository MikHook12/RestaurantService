package ru.liga.restaurant.kitchen.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Конфигурация топика отказов кухни.
 */
@Configuration
public class KafkaConfig {

    @Value("${app.kafka.order-errors-topic}")
    private String orderErrorsTopic;

    @Value("${app.kafka.partition-count}")
    private int partitions;

    @Value("${app.kafka.replica-count}")
    private int replicas;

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
}
