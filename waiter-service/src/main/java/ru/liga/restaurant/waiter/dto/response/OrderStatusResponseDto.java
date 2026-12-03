package ru.liga.restaurant.waiter.dto.response;

import ru.liga.restaurant.waiter.entity.OrderStatus;

/**
 * Идентификатор и текущий статус заказа.
 *
 * @param orderId идентификатор заказа
 * @param status статус
 */
public record OrderStatusResponseDto(
        Long orderId,
        OrderStatus status
) {
}
