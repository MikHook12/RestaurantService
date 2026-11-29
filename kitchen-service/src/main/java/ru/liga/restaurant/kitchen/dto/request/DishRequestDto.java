package ru.liga.restaurant.kitchen.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record DishRequestDto(
        @NotNull
        @PositiveOrZero
        Long balance,

        @NotBlank
        String shortName,

        @NotBlank
        String dishComposition,

        @NotNull
        @Positive
        Integer cookingTime
) {
}