package ru.liga.restaurant.waiter.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;


/**
 * Конфигурационный класс для настройки Kafka топиков.
 */
@Configuration
public class KafkaConfig {

    @Value("${app.kafka.orders-topic}")
    private String topic;

    @Value("${app.kafka.partition-count}")
    private int partitions;

    @Value("${app.kafka.replica-count}")
    private int replicas;

    @Value("${app.kafka.retry-interval-ms}")
    private long retryInterval;


    /**
     * Создаёт топик для отправки заказов на кухню.
     *
     * @return топик заказов кухни
     */
    @Bean
    public NewTopic kitchenOrdersTopic() {

        return TopicBuilder.name(topic)
                .partitions(partitions)
                .replicas(replicas)
                .build();
    }

    /**
     * Повторяет обработку отказа при временной недоступности БД официантов.
     */
    @Bean
    public DefaultErrorHandler kafkaErrorHandler() {
        return new DefaultErrorHandler(new FixedBackOff(retryInterval, FixedBackOff.UNLIMITED_ATTEMPTS));
    }
}
