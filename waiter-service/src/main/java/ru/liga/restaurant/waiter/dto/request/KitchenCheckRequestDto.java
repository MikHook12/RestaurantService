package ru.liga.restaurant.waiter.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record KitchenCheckRequestDto(
        @Schema(description = "Блюда и количество порций для проверки")
        List<DishCheckRequestDto> positions
) {}
