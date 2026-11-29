package ru.liga.restaurant.kitchen.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record KitchenCheckRequestDto(
        @NotEmpty
        List<@NotNull @Valid DishCheckRequestDto> positions
) {
}