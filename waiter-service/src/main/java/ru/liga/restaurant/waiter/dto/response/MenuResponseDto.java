package ru.liga.restaurant.waiter.dto.response;

import java.math.BigDecimal;

public record MenuResponseDto(
        Long id,
        String dishName,
        BigDecimal cost
) {
}
