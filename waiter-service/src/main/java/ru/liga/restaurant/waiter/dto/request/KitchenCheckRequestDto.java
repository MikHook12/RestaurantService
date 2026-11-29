package ru.liga.restaurant.waiter.dto.request;

import java.util.List;

public record KitchenCheckRequestDto(
        List<DishCheckRequestDto> positions
) {}