package ru.liga.restaurant.kitchen.dto.response;

/**
 * Информация о блюде кухни.
 *
 * @param balance остаток порций
 * @param cookingTime время приготовления в минутах
 * @param dishComposition состав блюда
 * @param id идентификатор записи
 * @param shortName название блюда
 */
public record DishResponseDto(
        Long id,
        Long balance,
        String shortName,
        String dishComposition,
        Integer cookingTime
) {
}
