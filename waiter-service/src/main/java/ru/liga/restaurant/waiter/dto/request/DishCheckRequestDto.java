package ru.liga.restaurant.waiter.dto.request;

public record DishCheckRequestDto(
        Long dishId,
        Long quantity
) {}