package ru.liga.restaurant.kitchen.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DishCheckRequestDto(
        @NotNull(message = "Укажите идентификатор блюда")
        @Positive(message = "Идентификатор блюда должен быть больше нуля")
        Long dishId,

        @NotNull(message = "Укажите количество порций")
        @Positive(message = "Количество порций должно быть больше нуля")
        Long quantity
) {
}
