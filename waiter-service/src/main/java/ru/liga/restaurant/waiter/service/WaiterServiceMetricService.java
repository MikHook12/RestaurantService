package ru.liga.restaurant.waiter.service;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Метрики сервиса официантов.
 */
@Service
@RequiredArgsConstructor
public class WaiterServiceMetricService {

    private final MeterRegistry meterRegistry;

    /**
     * Увеличивает количество успешно созданных заказов.
     */
    public void countOrders() {
        meterRegistry.counter("restaurant.orders.successful")
                .increment();
    }
}