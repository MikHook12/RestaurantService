package ru.liga.restaurant.waiter.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * Заказ сервиса официантов.
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class WaiterOrder implements HasId {
    private Long id;
    private OrderStatus status;
    private OffsetDateTime createDttm;
    private Long waiterId;
    private String tableNo;
}
