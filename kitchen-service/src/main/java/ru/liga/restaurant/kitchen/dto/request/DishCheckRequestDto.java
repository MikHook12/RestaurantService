package ru.liga.restaurant.kitchen.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DishCheckRequestDto(
        @NotNull
        @Positive
        Long dishId,

        @NotNull
        @Positive
        Long quantity
) {
}