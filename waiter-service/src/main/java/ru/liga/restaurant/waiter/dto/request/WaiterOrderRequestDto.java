package ru.liga.restaurant.waiter.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record WaiterOrderRequestDto(
        @NotNull(message = "Укажите идентификатор официанта")
        @Positive(message = "Идентификатор официанта должен быть больше нуля")
        Long waiterId,

        @NotBlank(message = "Номер стола не должен быть пустым")
        String tableNo,

        @NotEmpty(message = "Заказ должен содержать хотя бы одну позицию")
        @Valid
        List<@NotNull(message = "Позиция заказа не должна быть пустой") OrderPositionRequestDto> positions
) {
}
