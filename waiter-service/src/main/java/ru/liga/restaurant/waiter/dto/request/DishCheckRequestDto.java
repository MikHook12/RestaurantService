package ru.liga.restaurant.waiter.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

public record DishCheckRequestDto(
        @Schema(description = "ID блюда кухни", example = "2")
        Long dishId,
        @Schema(description = "Количество требуемых порций", example = "2")
        Long quantity
) {}
