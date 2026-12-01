package ru.liga.restaurant.kitchen.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * Заказ на стороне кухни.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KitchenOrder {

    private Long id;
    private Long waiterOrderNo;
    private String status;
    private OffsetDateTime createDttm;
}
