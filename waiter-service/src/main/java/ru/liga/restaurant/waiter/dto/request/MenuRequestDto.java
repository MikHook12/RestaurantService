package ru.liga.restaurant.waiter.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record MenuRequestDto(
        @NotNull(message = "Укажите идентификатор блюда кухни")
        @Positive(message = "Идентификатор блюда кухни должен быть больше нуля")
        @Schema(description = "ID блюда кухни, с которым связана позиция меню", example = "2")
        Long dishId,

        @NotBlank(message = "Название блюда не должно быть пустым")
        @Schema(description = "Название блюда в меню", example = "Суп")
        String dishName,

        @NotNull(message = "Укажите цену блюда")
        @PositiveOrZero(message = "Цена блюда не может быть отрицательной")
        @Schema(description = "Цена блюда, не меньше нуля", example = "250.00")
        BigDecimal cost
) {
}
