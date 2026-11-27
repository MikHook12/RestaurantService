package ru.liga.restaurant.waiter.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MenuRequestDto {

    @NotBlank(message = "Название блюда не должно быть пустым")
    private String dishName;

    @NotNull(message = "Укажите цену блюда")
    @PositiveOrZero(message = "Цена блюда не может быть отрицательной")
    private BigDecimal cost;
}
