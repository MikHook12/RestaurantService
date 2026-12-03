package ru.liga.restaurant.waiter.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Позиция меню и количество порций для заказа.
 *
 * @param dishNum количество порций
 * @param menuPositionId идентификатор позиции меню
 */
public record OrderPositionRequestDto(
        @NotNull(message = "Укажите идентификатор позиции меню")
        @Positive(message = "Идентификатор позиции меню должен быть больше нуля")
        @Schema(description = "ID позиции меню, не ID блюда кухни", example = "1")
        Long menuPositionId,

        @NotNull(message = "Укажите количество блюда")
        @Positive(message = "Количество блюда должно быть больше нуля")
        @Schema(description = "Количество порций, целое число больше нуля", example = "2")
        Long dishNum
) {
}
