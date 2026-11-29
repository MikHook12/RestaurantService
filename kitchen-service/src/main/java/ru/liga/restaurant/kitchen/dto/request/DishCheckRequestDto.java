package ru.liga.restaurant.kitchen.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DishCheckRequestDto(
        @NotNull(message = "Укажите идентификатор блюда")
        @Positive(message = "Идентификатор блюда должен быть больше нуля")
        @Schema(description = "ID блюда кухни", example = "2")
        Long dishId,

        @NotNull(message = "Укажите количество порций")
        @Positive(message = "Количество порций должно быть больше нуля")
        @Schema(description = "Количество требуемых порций", example = "2")
        Long quantity
) {
}
