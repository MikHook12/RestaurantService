package ru.liga.restaurant.kitchen.dto.response;

/**
 * Информация о блюде кухни.
 */
public record DishResponseDto(
        Long id,
        Long balance,
        String shortName,
        String dishComposition,
        Integer cookingTime
) {
}
