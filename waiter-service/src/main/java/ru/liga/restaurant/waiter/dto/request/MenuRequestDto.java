package ru.liga.restaurant.waiter.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * Данные для создания или изменения позиции меню.
 *
 * @param cost цена блюда
 * @param dishName название блюда
 */
public record MenuRequestDto(
        @NotBlank(message = "Название блюда не должно быть пустым")
        @Schema(description = "Название блюда в меню", example = "Суп")
        String dishName,

        @NotNull(message = "Укажите цену блюда")
        @PositiveOrZero(message = "Цена блюда не может быть отрицательной")
        @Schema(description = "Цена блюда, не меньше нуля", example = "250.00")
        BigDecimal cost
) {
}
