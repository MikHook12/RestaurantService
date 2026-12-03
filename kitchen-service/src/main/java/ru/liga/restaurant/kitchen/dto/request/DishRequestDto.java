package ru.liga.restaurant.kitchen.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Данные для создания блюда.
 *
 * @param balance остаток порций
 * @param cookingTime время приготовления в минутах
 * @param dishComposition состав блюда
 * @param shortName название блюда
 */
public record DishRequestDto(
        @NotNull(message = "Укажите остаток порций")
        @PositiveOrZero(message = "Остаток порций не может быть отрицательным")
        @Schema(description = "Остаток порций, целое неотрицательное число", example = "10")
        Long balance,

        @NotBlank(message = "Название блюда не должно быть пустым")
        @Schema(description = "Название блюда", example = "Суп")
        String shortName,

        @NotBlank(message = "Состав блюда не должен быть пустым")
        @Schema(description = "Состав блюда", example = "Вода, овощи, соль")
        String dishComposition,

        @NotNull(message = "Укажите время приготовления")
        @Positive(message = "Время приготовления должно быть больше нуля")
        @Schema(description = "Время приготовления в минутах, целое число больше нуля", example = "15")
        Integer cookingTime
) {
}
