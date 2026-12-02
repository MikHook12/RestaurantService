package ru.liga.restaurant.waiter.dto.response;

import ru.liga.restaurant.waiter.entity.OrderStatus;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Заказ и его позиции в ответе.
 *
 * @param createDttm время создания заказа
 * @param id идентификатор записи
 * @param positions позиции заказа
 * @param status статус
 * @param tableNo номер стола
 * @param waiterId идентификатор официанта
 */
public record WaiterOrderResponseDto(
        Long id,
        OrderStatus status,
        OffsetDateTime createDttm,
        Long waiterId,
        String tableNo,
        List<OrderPositionResponseDto> positions
) {
}
