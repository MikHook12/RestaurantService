package ru.liga.restaurant.waiter.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * Данные официанта.
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class WaiterAccount {
    private Long id;
    private String name;
    private OffsetDateTime employmentDate;
}
