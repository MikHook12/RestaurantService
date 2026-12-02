package ru.liga.restaurant.waiter.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

/**
 * Данные для создания заказа с его позициями.
 *
 * @param positions позиции заказа
 * @param tableNo номер стола
 * @param waiterId идентификатор официанта
 */
public record WaiterOrderRequestDto(
        @NotNull(message = "Укажите идентификатор официанта")
        @Positive(message = "Идентификатор официанта должен быть больше нуля")
        @Schema(description = "ID официанта; в заглушке проверяется положительное значение", example = "1")
        Long waiterId,

        @NotBlank(message = "Номер стола не должен быть пустым")
        @Schema(description = "Номер стола", example = "A1")
        String tableNo,

        @NotEmpty(message = "Заказ должен содержать хотя бы одну позицию")
        @Valid
        @Schema(description = "Непустой список позиций заказа")
        List<@NotNull(message = "Позиция заказа не должна быть пустой") OrderPositionRequestDto> positions
) {
}
