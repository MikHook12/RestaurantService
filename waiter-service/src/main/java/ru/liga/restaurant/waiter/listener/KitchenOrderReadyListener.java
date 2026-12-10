package ru.liga.restaurant.waiter.listener;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import ru.liga.restaurant.waiter.service.order.KitchenOrderReadyService;
import ru.liga.restaurant.waiter.service.xml.OrderReadyXmlService;
import ru.liga.restaurant.waiter.xml.ready.OrderType;

/**
 * Получение сообщений готовности заказов кухни через Kafka.
 */
@Service
@RequiredArgsConstructor
public class KitchenOrderReadyListener {

    private final OrderReadyXmlService orderReadyXmlService;
    private final KitchenOrderReadyService kitchenOrderReadyService;

    /**
     * Читает XML готовности и меняет статус заказа официанта.
     */
    @KafkaListener(topics = "${app.kafka.order-ready-topic}",
                   groupId = "${spring.kafka.consumer.group-id}")
    public void handle(String xml) {
        OrderType order = orderReadyXmlService.fromXml(xml);
        long orderNo = order.getOrderNo().longValueExact();
        if (orderNo <= 0) {
            throw new IllegalArgumentException("Номер заказа должен быть положительным");
        }
        kitchenOrderReadyService.markReady(orderNo);
    }
}
