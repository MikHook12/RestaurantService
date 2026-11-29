package ru.liga.restaurant.kitchen.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DishUpdateRequestDto(
        @NotBlank(message = "Состав блюда не должен быть пустым")
        String dishComposition,

        @NotNull(message = "Укажите время приготовления")
        @Positive(message = "Время приготовления должно быть больше нуля")
        Integer cookingTime
) {
}
