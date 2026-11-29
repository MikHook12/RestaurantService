package ru.liga.restaurant.kitchen.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record KitchenCheckRequestDto(
        @NotEmpty(message = "Заказ должен содержать хотя бы одну позицию")
        List<@NotNull(message = "Позиция заказа не должна быть пустой") @Valid DishCheckRequestDto> positions
) {
}
