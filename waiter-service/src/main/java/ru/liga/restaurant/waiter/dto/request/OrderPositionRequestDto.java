package ru.liga.restaurant.waiter.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderPositionRequestDto(
        @NotNull(message = "Укажите идентификатор позиции меню")
        @Positive(message = "Идентификатор позиции меню должен быть больше нуля")
        Long menuPositionId,

        @NotNull(message = "Укажите количество блюда")
        @Positive(message = "Количество блюда должно быть больше нуля")
        Long dishNum
) {
}
