package ru.liga.restaurant.kitchen.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Список блюд и количества порций для проверки заказа.
 *
 * @param positions позиции заказа
 */
public record KitchenCheckRequestDto(
        @NotEmpty(message = "Заказ должен содержать хотя бы одну позицию")
        @Schema(description = "Блюда и количество порций для проверки")
        List<@NotNull(message = "Позиция заказа не должна быть пустой") @Valid DishCheckRequestDto> positions
) {
}
