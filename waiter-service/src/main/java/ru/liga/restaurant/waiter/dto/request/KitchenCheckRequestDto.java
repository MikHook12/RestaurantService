package ru.liga.restaurant.waiter.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * Список блюд и количества порций для проверки заказа.
 *
 * @param positions позиции заказа
 */
public record KitchenCheckRequestDto(
        @Schema(description = "Блюда и количество порций для проверки")
        List<DishCheckRequestDto> positions
) {
}
