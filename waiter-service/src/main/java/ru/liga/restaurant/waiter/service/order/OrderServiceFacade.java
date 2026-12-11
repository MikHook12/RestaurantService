package ru.liga.restaurant.waiter.service.order;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.liga.restaurant.waiter.dto.request.WaiterOrderRequestDto;
import ru.liga.restaurant.waiter.dto.response.WaiterOrderResponseDto;
import ru.liga.restaurant.waiter.service.WaiterServiceMetricService;

/**
 * Создание заказа с подсчётом метрики после сохранения.
 */
@Service
@RequiredArgsConstructor
public class OrderServiceFacade {

    private final OrderService orderService;
    private final WaiterServiceMetricService metricService;

    /**
     * Создаёт заказ и увеличивает счётчик успешных заказов.
     */
    public WaiterOrderResponseDto create(WaiterOrderRequestDto request) {
        WaiterOrderResponseDto response = orderService.create(request);
        metricService.countOrders();
        return response;
    }
}