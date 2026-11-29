package ru.liga.restaurant.waiter.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Menu implements HasId {
    private Long id;
    private Long dishId;
    private String dishName;
    private BigDecimal cost;
}
