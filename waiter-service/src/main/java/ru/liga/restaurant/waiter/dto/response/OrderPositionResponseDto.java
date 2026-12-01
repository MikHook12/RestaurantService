package ru.liga.restaurant.waiter.dto.response;

/**
 * Данные сохранённой позиции заказа.
 */
public record OrderPositionResponseDto(
        Long id,
        Long menuPositionId,
        Long dishNum
) {
}
