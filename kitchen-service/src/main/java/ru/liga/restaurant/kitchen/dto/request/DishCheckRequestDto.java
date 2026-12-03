package ru.liga.restaurant.kitchen.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Название блюда и количество порций для проверки кухни.
 *
 * @param dishName название блюда
 * @param quantity необходимое количество порций
 */
public record DishCheckRequestDto(
        @NotBlank(message = "Название блюда не должно быть пустым")
        @Schema(description = "Название блюда, совпадающее с shortName на кухне", example = "Суп")
        String dishName,

        @NotNull(message = "Укажите количество порций")
        @Positive(message = "Количество порций должно быть больше нуля")
        @Schema(description = "Количество требуемых порций", example = "2")
        Long quantity
) {
}
