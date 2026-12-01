package ru.liga.restaurant.waiter.dto.response;

import ru.liga.restaurant.waiter.entity.OrderStatus;

/**
 * Идентификатор и текущий статус заказа.
 */
public record OrderStatusResponseDto(
        Long orderId,
        OrderStatus status
) {
}
