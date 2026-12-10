package ru.liga.restaurant.kitchen.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import ru.liga.restaurant.kitchen.exception.KitchenOrderRejectedException;
import ru.liga.restaurant.kitchen.producer.KitchenOrderErrorProducer;
import ru.liga.restaurant.kitchen.service.KitchenOrderService;
import ru.liga.restaurant.kitchen.service.OrderXmlService;
import ru.liga.restaurant.kitchen.xml.order.OrderType;

/**
 * Получение заказов официанта через Kafka.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KitchenOrderListener {

    private final OrderXmlService orderXmlService;
    private final KitchenOrderService kitchenOrderService;
    private final KitchenOrderErrorProducer kitchenOrderErrorProducer;


    /**
     * Получает XML заказа и сохраняет его на кухне.
     */
    @KafkaListener(topics = "${app.kafka.orders-topic}",
            groupId = "${spring.kafka.consumer.group-id}")
    public void handle(String xml) {
        OrderType order = orderXmlService.fromXml(xml);
        try {
            kitchenOrderService.accept(order);
        } catch (KitchenOrderRejectedException ex) {
            // Транзакция accept уже откатилась. Offset фиксируем после отправки отказа.
            kitchenOrderErrorProducer.send(order.getOrderNo().longValueExact(), ex.getMessage()).join();
        }
    }
}