package ru.liga.restaurant.waiter.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record MenuRequestDto(
        @NotBlank(message = "Название блюда не должно быть пустым")
        String dishName,

        @NotNull(message = "Укажите цену блюда")
        @PositiveOrZero(message = "Цена блюда не может быть отрицательной")
        BigDecimal cost
) {
}
