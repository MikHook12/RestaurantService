package ru.liga.restaurant.kitchen.dto.response;

/**
 * Результат проверки возможности приготовления заказа.
 */
public record KitchenCheckResponseDto(
        boolean canPrepare
) {
}
