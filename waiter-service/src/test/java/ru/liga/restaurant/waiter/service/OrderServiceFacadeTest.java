package ru.liga.restaurant.waiter.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import ru.liga.restaurant.waiter.dto.request.OrderPositionRequestDto;
import ru.liga.restaurant.waiter.dto.request.WaiterOrderRequestDto;
import ru.liga.restaurant.waiter.dto.response.WaiterOrderResponseDto;
import ru.liga.restaurant.waiter.entity.OrderStatus;
import ru.liga.restaurant.waiter.service.order.OrderService;
import ru.liga.restaurant.waiter.service.order.OrderServiceFacade;

import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Проверяет подсчёт метрики после успешного создания заказа через фасад.
 */
class OrderServiceFacadeTest {

    private static final String COUNTER_NAME = "restaurant.orders.successful";
    private static final String TABLE_NO = "A1";

    /**
     * Проверяет увеличение счётчика только после возврата результата сервиса.
     */
    @Test
    void createShouldIncrementCounterAfterServiceReturns() {
        OrderService orderService = mock(OrderService.class);
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        try {
            Counter counter = registry.counter(COUNTER_NAME);
            OrderServiceFacade facade = new OrderServiceFacade(orderService, new WaiterServiceMetricService(registry));
            WaiterOrderRequestDto request = request();
            WaiterOrderResponseDto expected = new WaiterOrderResponseDto(
                    1L, OrderStatus.NEW, OffsetDateTime.now(), 1L, TABLE_NO, List.of());
            when(orderService.create(request)).thenAnswer(invocation -> {
                assertEquals(0.0, counter.count());
                return expected;
            });

            WaiterOrderResponseDto response = facade.create(request);

            assertSame(expected, response);
            assertEquals(1.0, counter.count());
            verify(orderService).create(request);
        } finally {
            registry.close();
        }
    }

    /**
     * Проверяет отсутствие инкремента при ошибке сохранения или коммита.
     */
    @Test
    void createShouldNotIncrementCounterWhenServiceThrows() {
        OrderService orderService = mock(OrderService.class);
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        try {
            Counter counter = registry.counter(COUNTER_NAME);
            OrderServiceFacade facade = new OrderServiceFacade(orderService, new WaiterServiceMetricService(registry));
            WaiterOrderRequestDto request = request();
            DataIntegrityViolationException error = new DataIntegrityViolationException("Ошибка сохранения заказа");
            when(orderService.create(request)).thenThrow(error);

            DataIntegrityViolationException thrown = assertThrows(
                    DataIntegrityViolationException.class, () -> facade.create(request));

            assertSame(error, thrown);
            assertEquals(0.0, counter.count());
            verify(orderService).create(request);
        } finally {
            registry.close();
        }
    }

    private WaiterOrderRequestDto request() {
        return new WaiterOrderRequestDto(1L, TABLE_NO, List.of(new OrderPositionRequestDto(1L, 1L)));
    }
}
