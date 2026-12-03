package ru.liga.restaurant.waiter.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import ru.liga.restaurant.waiter.entity.OrderStatus;

/**
 * Новый статус заказа.
 *
 * @param status статус
 */
public record UpdateOrderStatusRequestDto(
        @NotNull(message = "Укажите статус заказа")
        @Schema(description = "Новое значение статуса, передаётся по имени", example = "READY")
        OrderStatus status
) {
}
