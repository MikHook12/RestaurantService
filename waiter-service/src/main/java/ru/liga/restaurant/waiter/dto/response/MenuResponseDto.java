package ru.liga.restaurant.waiter.dto.response;

import java.math.BigDecimal;

/**
 * Данные позиции меню в ответе.
 */
public record MenuResponseDto(
        Long id,
        String dishName,
        BigDecimal cost
) {
}
