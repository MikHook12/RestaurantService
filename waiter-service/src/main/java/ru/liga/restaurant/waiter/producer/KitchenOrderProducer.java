package ru.liga.restaurant.waiter.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * Отправка заказов на кухню через Kafka.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KitchenOrderProducer {

    private final KafkaTemplate<Long, String> kafkaTemplate;

    @Value("${app.kafka.orders-topic}")
    private String ordersTopic;

    /**
     * Отправляет XML заказа на кухню.
     */
    public CompletableFuture<Void> send(Long orderNo, String xml) {
        return kafkaTemplate.send(ordersTopic, orderNo, xml)
                .thenAccept(result ->
                        log.info("Заказ отправлен в Kafka: orderNo={}", orderNo));
    }
}