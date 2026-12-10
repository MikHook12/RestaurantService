package ru.liga.restaurant.waiter.service.order;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.liga.restaurant.waiter.producer.KitchenOrderProducer;

import java.util.concurrent.CompletableFuture;

/**
 * Отправка сохранённого заказа на кухню.
 */
@Service
@RequiredArgsConstructor
public class KitchenOrderDispatchService {

    private final KitchenOrderMessageService kitchenOrderMessageService;
    private final KitchenOrderProducer kitchenOrderProducer;

    /**
     * Подтверждает заказ, затем отправляет XML через Kafka.
     */
    public CompletableFuture<Void> send(Long orderId) {
        String xml = kitchenOrderMessageService.createXml(orderId);
        return kitchenOrderProducer.send(orderId, xml);
    }
}
