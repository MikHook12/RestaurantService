package ru.liga.restaurant.kitchen.dto.response;

public record DishResponseDto(
        Long id,
        Long balance,
        String shortName,
        String dishComposition,
        Integer cookingTime
) {
}
