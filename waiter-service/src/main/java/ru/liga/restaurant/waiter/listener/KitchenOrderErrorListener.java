package ru.liga.restaurant.waiter.listener;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import ru.liga.restaurant.waiter.service.order.KitchenOrderRejectionService;
import ru.liga.restaurant.waiter.service.xml.OrderErrorXmlService;
import ru.liga.restaurant.waiter.xml.error.ErrorResponseType;

/**
 * Получение отказов кухни через Kafka.
 */
@Service
@RequiredArgsConstructor
public class KitchenOrderErrorListener {

    private final OrderErrorXmlService orderErrorXmlService;
    private final KitchenOrderRejectionService kitchenOrderRejectionService;

    /**
     * Читает XML отказа и отменяет заказ официанта.
     */
    @KafkaListener(topics = "${app.kafka.order-errors-topic}",
                   groupId = "${spring.kafka.consumer.group-id}")
    public void handle(String xml) {
        ErrorResponseType error = orderErrorXmlService.fromXml(xml);
        long orderNo = error.getOrderNo().longValueExact();
        if (orderNo <= 0) {
            throw new IllegalArgumentException("Номер заказа должен быть положительным");
        }
        kitchenOrderRejectionService.reject(orderNo, error.getErrorMessage());
    }
}
