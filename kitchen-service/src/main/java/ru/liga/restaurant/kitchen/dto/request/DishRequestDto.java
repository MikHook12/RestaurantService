package ru.liga.restaurant.kitchen.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record DishRequestDto(
        @NotNull(message = "Укажите остаток порций")
        @PositiveOrZero(message = "Остаток порций не может быть отрицательным")
        Long balance,

        @NotBlank(message = "Название блюда не должно быть пустым")
        String shortName,

        @NotBlank(message = "Состав блюда не должен быть пустым")
        String dishComposition,

        @NotNull(message = "Укажите время приготовления")
        @Positive(message = "Время приготовления должно быть больше нуля")
        Integer cookingTime
) {
}
