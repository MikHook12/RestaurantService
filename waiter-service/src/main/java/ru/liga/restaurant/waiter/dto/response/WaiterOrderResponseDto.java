package ru.liga.restaurant.waiter.dto.response;

import ru.liga.restaurant.waiter.entity.OrderStatus;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Заказ и его позиции в ответе.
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
