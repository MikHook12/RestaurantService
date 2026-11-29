package ru.liga.restaurant.waiter.dto.response;

import java.math.BigDecimal;

public record MenuResponseDto(
        Long id,
        Long dishId,
        String dishName,
        BigDecimal cost
) {
}
