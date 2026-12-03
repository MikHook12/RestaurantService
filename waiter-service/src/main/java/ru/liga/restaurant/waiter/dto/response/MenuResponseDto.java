package ru.liga.restaurant.waiter.dto.response;

import java.math.BigDecimal;

/**
 * Данные позиции меню в ответе.
 *
 * @param cost цена блюда
 * @param dishName название блюда
 * @param id идентификатор записи
 */
public record MenuResponseDto(
        Long id,
        String dishName,
        BigDecimal cost
) {
}
