package ru.liga.restaurant.waiter.dto.response;

/**
 * Результат проверки возможности приготовления заказа.
 *
 * @param canPrepare возможность приготовления заказа
 */
public record KitchenCheckResponseDto(
        boolean canPrepare
) {
}
