package ru.liga.restaurant.kitchen.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Состав и время приготовления для обновления блюда.
 *
 * @param cookingTime время приготовления в минутах
 * @param dishComposition состав блюда
 */
public record DishUpdateRequestDto(
        @NotBlank(message = "Состав блюда не должен быть пустым")
        @Schema(description = "Новый состав блюда", example = "Вода, овощи, соль, зелень")
        String dishComposition,

        @NotNull(message = "Укажите время приготовления")
        @Positive(message = "Время приготовления должно быть больше нуля")
        @Schema(description = "Новое время приготовления в минутах", example = "20")
        Integer cookingTime
) {
}
