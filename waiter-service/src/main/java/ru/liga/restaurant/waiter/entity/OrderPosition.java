package ru.liga.restaurant.waiter.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Позиция заказа с количеством порций и ссылкой на меню.
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class OrderPosition implements HasId {
    private Long id;
    private Long dishNum;
    private Long menuPositionId;
    private Long orderId;
}
