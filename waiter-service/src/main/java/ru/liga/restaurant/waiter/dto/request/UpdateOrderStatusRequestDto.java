package ru.liga.restaurant.waiter.dto.request;

import jakarta.validation.constraints.NotNull;
import ru.liga.restaurant.waiter.entity.OrderStatus;

public record UpdateOrderStatusRequestDto(
        @NotNull(message = "Укажите статус заказа")
        OrderStatus status
) {
}
