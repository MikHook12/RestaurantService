package ru.liga.restaurant.kitchen.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import ru.liga.restaurant.kitchen.service.OrderReadyXmlService;

import java.util.concurrent.CompletableFuture;

/**
 * Отправка XML готовности заказа официанту.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KitchenOrderReadyProducer {

    private final KafkaTemplate<Long, String> kafkaTemplate;
    private final OrderReadyXmlService orderReadyXmlService;

    @Value("${app.kafka.order-ready-topic}")
    private String orderReadyTopic;

    /**
     * Отправляет номер готового заказа официанта в Kafka.
     */
    public CompletableFuture<Void> send(Long orderNo) {
        String xml = orderReadyXmlService.toXml(orderNo);
        return kafkaTemplate.send(orderReadyTopic, orderNo, xml)
                .thenAccept(result -> log.info("Готовность заказа отправлена: orderNo={}", orderNo));
    }
}
