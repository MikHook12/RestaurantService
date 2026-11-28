package ru.liga.restaurant.waiter.dto.response;

import ru.liga.restaurant.waiter.entity.OrderStatus;

public record OrderStatusResponseDto(
        Long orderId,
        OrderStatus status
) {
}
