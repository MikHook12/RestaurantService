package ru.liga.restaurant.waiter.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Название блюда и количество порций для проверки кухни.
 *
 * @param dishName название блюда
 * @param quantity необходимое количество порций
 */
public record DishCheckRequestDto(
        @Schema(description = "Название блюда, совпадающее с shortName на кухне", example = "Суп")
        String dishName,
        @Schema(description = "Количество требуемых порций", example = "2")
        Long quantity
) {
}
