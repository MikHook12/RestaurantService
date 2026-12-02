package ru.liga.restaurant.kitchen.dto.response;

/**
 * Результат проверки возможности приготовления заказа.
 *
 * @param canPrepare возможность приготовления заказа
 */
public record KitchenCheckResponseDto(
        boolean canPrepare
) {
}
