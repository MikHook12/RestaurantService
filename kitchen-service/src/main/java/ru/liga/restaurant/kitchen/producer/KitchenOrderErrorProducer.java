package ru.liga.restaurant.kitchen.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import ru.liga.restaurant.kitchen.service.OrderErrorXmlService;

import java.util.concurrent.CompletableFuture;

/**
 * Отправка XML отказа кухни официанту.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KitchenOrderErrorProducer {

    private final KafkaTemplate<Long, String> kafkaTemplate;
    private final OrderErrorXmlService orderErrorXmlService;

    @Value("${app.kafka.order-errors-topic}")
    private String orderErrorsTopic;

    /**
     * Возвращает подтверждение отправки отказа в Kafka.
     */
    public CompletableFuture<Void> send(Long orderNo, String reason) {
        String xml = orderErrorXmlService.toXml(orderNo, reason);
        return kafkaTemplate.send(orderErrorsTopic, orderNo, xml)
                .thenAccept(result -> log.info("Отказ кухни отправлен: orderNo={}, reason={}", orderNo, reason));
    }
}
