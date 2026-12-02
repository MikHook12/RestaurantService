package ru.liga.restaurant.kitchen.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Связь заказа кухни с блюдом и количеством порций.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderToDish {

    private Long kitchenOrderId;
    private Long dishId;
    private Long dishesNumber;
}
